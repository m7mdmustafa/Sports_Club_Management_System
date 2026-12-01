package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.ValidationException;
import com.cse.sportsclub.model.Coach;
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

import java.util.List;

/**
 * Sports activities screen.
 *
 * <p>This is where the generic sort is visible: the "Sort by" box feeds a
 * {@link java.util.Comparator} into {@code ClubManager.getActivitiesSorted},
 * which delegates to {@code ActivitySorter.sort}.</p>
 */
public class ActivitiesView extends BaseScreen {

    private static final String SORT_NAME = "Name (natural order)";
    private static final String SORT_FEE = "Monthly fee";
    private static final String SORT_CAPACITY = "Capacity";
    private static final String SORT_COACH = "Coach name";

    private static final String TYPE_TEAM = "Team Sport";
    private static final String TYPE_INDIVIDUAL = "Individual Sport";
    private static final String TYPE_FITNESS = "Fitness Class";

    private final TableView<SportsActivity> table = new TableView<>();
    private final ComboBox<String> sortBox = new ComboBox<>();
    private final Label details = new Label("Select an activity to see its pricing rule.");
    private final Label counter = new Label();

    public ActivitiesView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Sports Activities",
                "Every sport of the club - the list is always ordered with the generic sort method");

        table.getColumns().addAll(
                TableUtils.text("ID", SportsActivity::getActivityId, 65),
                TableUtils.text("Activity", SportsActivity::getName, 175),
                TableUtils.text("Category", SportsActivity::getCategory, 95),
                TableUtils.text("Coach", a -> a.getCoach() == null ? "-" : a.getCoach().getFullName(), 160),
                TableUtils.text("Monthly fee", a -> UiKit.money(a.calculateMonthlyFee()), 120),
                TableUtils.text("Capacity", a -> String.valueOf(a.getCapacity()), 85),
                TableUtils.text("Room", SportsActivity::getRoom, 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No activity yet - add the first sport."));

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected == null) {
                details.setText("Select an activity to see its pricing rule.");
            } else {
                details.setText(selected.getName() + "  ·  " + selected.getCategory()
                        + "  ·  base " + UiKit.money(selected.getBaseMonthlyFee())
                        + "  →  charged " + UiKit.money(selected.calculateMonthlyFee())
                        + "   |   " + selected.describe());
            }
        });

        init();
    }

    @Override
    protected void buildContent() {
        sortBox.getItems().setAll(SORT_NAME, SORT_FEE, SORT_CAPACITY, SORT_COACH);
        sortBox.setValue(SORT_NAME);
        sortBox.setPrefWidth(190);
        sortBox.valueProperty().addListener((obs, old, value) -> reload());

        Button add = new Button("Add activity");
        add.getStyleClass().add("button-primary");
        add.setOnAction(e -> openForm(null));

        Button edit = new Button("Edit");
        edit.getStyleClass().add("button-secondary");
        edit.setOnAction(e -> {
            SportsActivity selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select an activity first.");
                return;
            }
            openForm(selected);
        });

        Button remove = new Button("Delete");
        remove.getStyleClass().add("button-danger");
        remove.setOnAction(e -> deleteSelected());

        counter.getStyleClass().add("hint-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, UiKit.formLabel("Sort by"), sortBox, spacer, counter, add, edit, remove);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        details.getStyleClass().add("hint-text");
        details.setWrapText(true);

        VBox card = new VBox(10, table, details);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    private void reload() {
        List<SportsActivity> activities = switch (sortBox.getValue() == null ? SORT_NAME : sortBox.getValue()) {
            case SORT_FEE -> club.getActivitiesSorted(SportsActivity.byFee());
            case SORT_CAPACITY -> club.getActivitiesSorted(SportsActivity.byCapacity());
            case SORT_COACH -> club.getActivitiesSorted(SportsActivity.byCoachName());
            default -> club.getActivitiesSortedByName();
        };
        table.getItems().setAll(activities);
        counter.setText(activities.size() + " activity(ies)");
    }

    @Override
    public void refresh() {
        reload();
    }

    private void openForm(SportsActivity existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "New activity" : "Edit activity " + existing.getActivityId());
        dialog.initOwner(UiKit.windowOf(this));

        ComboBox<String> type = new ComboBox<>();
        type.getItems().setAll(TYPE_TEAM, TYPE_INDIVIDUAL, TYPE_FITNESS);
        type.setValue(TYPE_TEAM);
        type.setPrefWidth(280);

        TextField name = UiKit.textField("e.g. Volleyball Team");
        TextField baseFee = UiKit.textField("300");
        TextField capacity = UiKit.textField("20");
        TextField room = UiKit.textField("Court 1");
        ComboBox<Coach> coach = UiKit.combo(club.getCoaches());

        Label extra1Label = UiKit.formLabel("Team size");
        TextField extra1 = UiKit.textField("11");
        Label extra2Label = UiKit.formLabel("League");
        TextField extra2 = UiKit.textField("Junior League");

        type.valueProperty().addListener((obs, old, value) -> {
            if (TYPE_INDIVIDUAL.equals(value)) {
                extra1Label.setText("Session minutes");
                extra1.setPromptText("45");
                extra2Label.setText("Level");
                extra2.setPromptText("Beginner / Intermediate / Advanced");
            } else if (TYPE_FITNESS.equals(value)) {
                extra1Label.setText("Sessions per week");
                extra1.setPromptText("3");
                extra2Label.setText("Intensity");
                extra2.setPromptText("Low / Medium / High");
            } else {
                extra1Label.setText("Team size");
                extra1.setPromptText("11");
                extra2Label.setText("League");
                extra2.setPromptText("Junior League");
            }
        });

        boolean editing = existing != null;
        if (editing) {
            type.setValue(TYPE_TEAM);
            type.setDisable(true);
            name.setText(existing.getName());
            baseFee.setText(String.valueOf(existing.getBaseMonthlyFee()));
            capacity.setText(String.valueOf(existing.getCapacity()));
            room.setText(existing.getRoom());
            coach.setValue(existing.getCoach());
            extra1.setDisable(true);
            extra2.setDisable(true);
        }
        if (!club.getCoaches().isEmpty() && coach.getValue() == null) {
            coach.getSelectionModel().selectFirst();
        }

        VBox form = new VBox(6,
                UiKit.field("Type", type),
                UiKit.field("Activity name", name),
                UiKit.field("Base monthly fee", baseFee),
                UiKit.field("Capacity", capacity),
                UiKit.field("Room", room),
                UiKit.field("Coach", coach),
                new VBox(4, extra1Label, extra1),
                new VBox(4, extra2Label, extra2));

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double fee = com.cse.sportsclub.service.Validators.parseAmount(baseFee.getText());
                int cap = parseInt(capacity.getText(), "Capacity");
                Coach selectedCoach = coach.getValue();
                if (editing) {
                    club.updateActivity(existing, name.getText(), fee, cap, room.getText(), selectedCoach);
                } else {
                    int number = parseInt(extra1.getText(), extra1Label.getText());
                    String text = extra2.getText();
                    switch (type.getValue()) {
                        case TYPE_INDIVIDUAL -> club.addIndividualSport(name.getText(), fee, cap,
                                room.getText(), selectedCoach, number, text);
                        case TYPE_FITNESS -> club.addFitnessClass(name.getText(), fee, cap,
                                room.getText(), selectedCoach, number, text);
                        default -> club.addTeamSport(name.getText(), fee, cap,
                                room.getText(), selectedCoach, number, text);
                    }
                }
                persist();
                reload();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private int parseInt(String raw, String field) throws ValidationException {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new ValidationException(field, field + " must be a whole number.");
        }
    }

    private void deleteSelected() {
        SportsActivity selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select an activity first.");
            return;
        }
        if (!requireAdmin("delete activities")) {
            return;
        }
        if (!UiKit.confirm(UiKit.windowOf(this), "Delete activity",
                "Delete \"" + selected.getName() + "\" and its schedule?")) {
            return;
        }
        runSafely(() -> {
            club.removeActivity(selected.getActivityId());
            persist();
            reload();
        });
    }
}
