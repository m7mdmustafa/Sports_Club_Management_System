package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.ValidationException;
import com.cse.sportsclub.model.Schedule;
import com.cse.sportsclub.model.SportsActivity;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Weekly timetable of every activity, with room-conflict protection. */
public class SchedulesView extends BaseScreen {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final TableView<Schedule> table = new TableView<>();
    private final Label counter = new Label();

    public SchedulesView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Schedules",
                "Weekly slots per activity; the club refuses two sessions in the same room");
        buildTable();
        init();
    }

    private void buildTable() {
        table.getColumns().addAll(
                TableUtils.text("ID", Schedule::getScheduleId, 70),
                TableUtils.text("Day", s -> s.getDay().toString(), 110),
                TableUtils.text("Start", s -> s.getStartTime().format(HH_MM), 80),
                TableUtils.text("End", s -> s.getEndTime().format(HH_MM), 80),
                TableUtils.text("Room", Schedule::getRoom, 110),
                TableUtils.text("Activity", s -> s.getActivity() == null ? "-" : s.getActivity().getName(), 180),
                TableUtils.text("Coach", s -> s.getActivity() == null || s.getActivity().getCoach() == null
                        ? "-" : s.getActivity().getCoach().getFullName(), 160));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No slot defined yet."));
    }

    @Override
    protected void buildContent() {
        Button add = new Button("Add slot");
        add.getStyleClass().add("button-primary");
        add.setOnAction(e -> openForm());

        Button remove = new Button("Delete");
        remove.getStyleClass().add("button-danger");
        remove.setOnAction(e -> deleteSelected());

        counter.getStyleClass().add("hint-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, spacer, counter, add, remove);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    @Override
    public void refresh() {
        table.getItems().setAll(club.getSchedulesSorted());
        counter.setText(club.getSchedules().size() + " slot(s)");
    }

    private void openForm() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New schedule slot");
        dialog.initOwner(UiKit.windowOf(this));

        ComboBox<SportsActivity> activity = UiKit.combo(club.getActivitiesSortedByName());
        ComboBox<DayOfWeek> day = UiKit.combo(java.util.List.of(DayOfWeek.values()));
        day.setValue(DayOfWeek.MONDAY);

        TextField start = UiKit.textField("17:00");
        TextField end = UiKit.textField("18:30");
        TextField room = UiKit.textField("Field A");

        activity.valueProperty().addListener((obs, old, value) -> {
            if (value != null && (room.getText() == null || room.getText().isBlank())) {
                room.setText(value.getRoom());
            }
        });
        if (!club.getActivities().isEmpty()) {
            activity.getSelectionModel().selectFirst();
        }

        VBox form = new VBox(6,
                UiKit.field("Activity", activity),
                UiKit.field("Day of week", day),
                UiKit.field("Start time (HH:mm)", start),
                UiKit.field("End time (HH:mm)", end),
                UiKit.field("Room", room));

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                LocalTime from = parseTime(start.getText(), "Start time");
                LocalTime to = parseTime(end.getText(), "End time");
                club.addSchedule(activity.getValue(), day.getValue(), from, to, room.getText());
                persist();
                refresh();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private LocalTime parseTime(String raw, String field) throws ValidationException {
        try {
            return LocalTime.parse(raw.trim(), HH_MM);
        } catch (DateTimeParseException ex) {
            throw new ValidationException(field, field + " must look like 17:00.");
        }
    }

    private void deleteSelected() {
        Schedule selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a slot in the table first.");
            return;
        }
        if (!UiKit.confirm(UiKit.windowOf(this), "Delete slot",
                "Delete slot " + selected.getScheduleId() + "?")) {
            return;
        }
        runSafely(() -> {
            club.removeSchedule(selected.getScheduleId());
            persist();
            refresh();
        });
    }
}
