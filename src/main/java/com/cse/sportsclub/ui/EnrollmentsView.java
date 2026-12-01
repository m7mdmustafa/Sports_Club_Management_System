package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.EnrollmentStatus;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.PaymentMethod;
import com.cse.sportsclub.model.SportsActivity;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;
import com.cse.sportsclub.service.Validators;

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

/** Subscriptions: which member joined which activity, and what is still owed. */
public class EnrollmentsView extends BaseScreen {

    private final TableView<Enrollment> table = new TableView<>();
    private final Label counter = new Label();
    private final Label summary = new Label();

    public EnrollmentsView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Subscriptions",
                "Enrol a member in an activity, cancel it, or collect the monthly fee");

        table.getColumns().addAll(
                TableUtils.text("ID", Enrollment::getEnrollmentId, 70),
                TableUtils.text("Member", e -> e.getMember().getFullName(), 170),
                TableUtils.text("Activity", e -> e.getActivity().getName(), 165),
                TableUtils.text("Started", e -> e.getStartDate().toString(), 100),
                TableUtils.text("Status", e -> e.getStatus().toString(), 95),
                TableUtils.text("Due", e -> UiKit.money(e.getTotalDue()), 120),
                TableUtils.text("Paid", e -> UiKit.money(e.getAmountPaid()), 120),
                TableUtils.text("Balance", e -> UiKit.money(e.getBalance()), 120));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No subscription yet."));

        init();
    }

    @Override
    protected void buildContent() {
        Button enroll = new Button("New subscription");
        enroll.getStyleClass().add("button-primary");
        enroll.setOnAction(e -> openEnrollDialog());

        Button pay = new Button("Take payment");
        pay.getStyleClass().add("button-secondary");
        pay.setOnAction(e -> {
            Enrollment selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a subscription first.");
                return;
            }
            openPaymentDialog(selected);
        });

        Button cancel = new Button("Cancel subscription");
        cancel.getStyleClass().add("button-danger");
        cancel.setOnAction(e -> cancelSelected());

        counter.getStyleClass().add("hint-text");
        summary.getStyleClass().add("hint-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, summary, spacer, counter, enroll, pay, cancel);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    @Override
    public void refresh() {
        table.getItems().setAll(club.getEnrollments());
        counter.setText(club.getEnrollments().size() + " subscription(s)");
        summary.setText("Active: " + club.countActiveEnrollments()
                + "   ·   Outstanding: " + UiKit.money(club.outstandingBalance()));
    }

    private void openEnrollDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New subscription");
        dialog.initOwner(UiKit.windowOf(this));

        List<Member> members = club.getMembers();
        List<SportsActivity> activities = club.getActivitiesSortedByName();
        if (members.isEmpty() || activities.isEmpty()) {
            UiKit.warn(UiKit.windowOf(this), "Cannot subscribe",
                    "You need at least one member and one activity first.");
            return;
        }

        ComboBox<Member> member = UiKit.combo(members);
        ComboBox<SportsActivity> activity = UiKit.combo(activities);
        member.getSelectionModel().selectFirst();
        activity.getSelectionModel().selectFirst();

        Label capacityInfo = new Label();
        capacityInfo.getStyleClass().add("hint-text");
        activity.valueProperty().addListener((obs, old, value) -> {
            if (value != null) {
                capacityInfo.setText(UiKit.money(value.calculateMonthlyFee()) + " per month  ·  "
                        + club.countActiveEnrollments(value) + " / " + value.getCapacity() + " places taken");
            }
        });
        activity.getSelectionModel().selectFirst();

        VBox form = new VBox(6,
                UiKit.field("Member", member),
                UiKit.field("Activity", activity),
                capacityInfo);

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                club.enroll(member.getValue(), activity.getValue());
                persist();
                refresh();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void openPaymentDialog(Enrollment enrollment) {
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            UiKit.warn(UiKit.windowOf(this), "Subscription closed",
                    "Only active subscriptions can receive a payment.");
            return;
        }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Payment for " + enrollment.getEnrollmentId());
        dialog.initOwner(UiKit.windowOf(this));

        TextField amount = UiKit.textField(String.format("%.2f", enrollment.getBalance()));
        ComboBox<PaymentMethod> method = UiKit.combo(List.of(PaymentMethod.values()));
        method.setValue(PaymentMethod.CASH);
        TextField note = UiKit.textField("Optional note");

        Label info = new Label("Outstanding balance: " + UiKit.money(enrollment.getBalance()));
        info.getStyleClass().add("hint-text");

        VBox form = new VBox(6,
                info,
                UiKit.field("Amount", amount),
                UiKit.field("Method", method),
                UiKit.field("Note", note));

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                double value = Validators.parseAmount(amount.getText());
                club.recordPayment(enrollment.getEnrollmentId(), value, method.getValue(), note.getText());
                persist();
                refresh();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void cancelSelected() {
        Enrollment selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a subscription first.");
            return;
        }
        if (selected.getStatus() != EnrollmentStatus.ACTIVE) {
            UiKit.warn(UiKit.windowOf(this), "Already closed", "This subscription is not active.");
            return;
        }
        if (!UiKit.confirm(UiKit.windowOf(this), "Cancel subscription",
                "Cancel " + selected.getMember().getFullName() + " from "
                        + selected.getActivity().getName() + "?")) {
            return;
        }
        runSafely(() -> {
            club.cancelEnrollment(selected.getEnrollmentId());
            persist();
            refresh();
        });
    }
}
