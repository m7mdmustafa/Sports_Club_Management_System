package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.model.Coach;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/** Coaching staff management. */
public class CoachesView extends BaseScreen {

    private final TableView<Coach> table = new TableView<>();
    private final Label counter = new Label();

    public CoachesView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Coaches",
                "The staff who deliver every activity, with their salary and specialization");

        table.getColumns().addAll(
                TableUtils.text("ID", Coach::getId, 65),
                TableUtils.text("Full name", Coach::getFullName, 180),
                TableUtils.text("Specialization", Coach::getSpecialization, 190),
                TableUtils.text("E-mail", Coach::getEmail, 200),
                TableUtils.text("Phone", Coach::getPhone, 115),
                TableUtils.text("Salary", c -> UiKit.money(c.getMonthlySalary()), 130),
                TableUtils.text("Hired", c -> c.getHireDate().toString(), 100));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No coach registered yet."));

        init();
    }

    @Override
    protected void buildContent() {
        Button add = new Button("Add coach");
        add.getStyleClass().add("button-primary");
        add.setOnAction(e -> openForm(null));

        Button edit = new Button("Edit");
        edit.getStyleClass().add("button-secondary");
        edit.setOnAction(e -> {
            Coach selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a coach in the table first.");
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

        HBox toolbar = new HBox(10, spacer, counter, add, edit, remove);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    @Override
    public void refresh() {
        table.getItems().setAll(club.getCoaches());
        counter.setText(club.getCoaches().size() + " coach(es)");
    }

    private void openForm(Coach existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "New coach" : "Edit coach " + existing.getId());
        dialog.initOwner(UiKit.windowOf(this));

        TextField name = UiKit.textField("e.g. Ahmed Hassan");
        TextField email = UiKit.textField("name@club.com");
        TextField phone = UiKit.textField("01000000000");
        TextField specialization = UiKit.textField("Football / Tennis / Fitness ...");
        TextField salary = UiKit.textField("12000");

        if (existing != null) {
            name.setText(existing.getFullName());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            specialization.setText(existing.getSpecialization());
            salary.setText(String.valueOf(existing.getMonthlySalary()));
        }

        VBox form = new VBox(6,
                UiKit.field("Full name", name),
                UiKit.field("E-mail", email),
                UiKit.field("Phone", phone),
                UiKit.field("Specialization", specialization),
                UiKit.field("Monthly salary", salary));

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double amount = com.cse.sportsclub.service.Validators.parseAmount(salary.getText());
                if (existing == null) {
                    club.addCoach(name.getText(), email.getText(), phone.getText(),
                            specialization.getText(), amount, LocalDate.now());
                } else {
                    club.updateCoach(existing, name.getText(), email.getText(), phone.getText(),
                            specialization.getText(), amount);
                }
                persist();
                refresh();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Coach selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a coach in the table first.");
            return;
        }
        if (!requireAdmin("delete coaches")) {
            return;
        }
        if (!UiKit.confirm(UiKit.windowOf(this), "Delete coach",
                "Delete " + selected.getFullName() + " permanently?")) {
            return;
        }
        runSafely(() -> {
            club.removeCoach(selected.getId());
            persist();
            refresh();
        });
    }
}
