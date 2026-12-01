package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.model.Enrollment;
import com.cse.sportsclub.model.EnrollmentStatus;
import com.cse.sportsclub.model.Payment;
import com.cse.sportsclub.model.PaymentMethod;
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
import java.util.stream.Collectors;

/** Cash desk: every receipt issued by the club plus a new-payment form. */
public class PaymentsView extends BaseScreen {

    private final TableView<Payment> table = new TableView<>();
    private final Label counter = new Label();
    private final Label summary = new Label();

    public PaymentsView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Payments",
                "Money collected from members; every receipt is immutable once issued");

        table.getColumns().addAll(
                TableUtils.text("Receipt", Payment::getPaymentId, 80),
                TableUtils.text("Member", Payment::getMemberName, 175),
                TableUtils.text("Reference", Payment::getReference, 95),
                TableUtils.text("Amount", p -> UiKit.money(p.getAmount()), 125),
                TableUtils.text("Date", p -> p.getPaymentDate().toString(), 105),
                TableUtils.text("Method", p -> p.getMethod().getLabel(), 110),
                TableUtils.text("Note", Payment::getNote, 180));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No payment recorded yet."));

        init();
    }

    @Override
    protected void buildContent() {
        Button pay = new Button("New payment");
        pay.getStyleClass().add("button-primary");
        pay.setOnAction(e -> openPaymentDialog());

        counter.getStyleClass().add("hint-text");
        summary.getStyleClass().add("hint-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, summary, spacer, counter, pay);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    @Override
    public void refresh() {
        table.getItems().setAll(club.getPaymentsSorted());
        counter.setText(club.getPayments().size() + " receipt(s)");
        summary.setText("Collected: " + UiKit.money(club.totalRevenue())
                + "   ·   Outstanding: " + UiKit.money(club.outstandingBalance()));
    }

    private void openPaymentDialog() {
        List<Enrollment> open = club.getEnrollments().stream()
                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                .collect(Collectors.toList());
        if (open.isEmpty()) {
            UiKit.warn(UiKit.windowOf(this), "Nothing to invoice",
                    "There is no active subscription with an outstanding balance.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("New payment");
        dialog.initOwner(UiKit.windowOf(this));

        ComboBox<Enrollment> enrollment = UiKit.combo(open);
        enrollment.getSelectionModel().selectFirst();

        TextField amount = UiKit.textField("0.00");
        ComboBox<PaymentMethod> method = UiKit.combo(List.of(PaymentMethod.values()));
        method.setValue(PaymentMethod.CASH);
        TextField note = UiKit.textField("Optional note");

        Label info = new Label();
        info.getStyleClass().add("hint-text");
        enrollment.valueProperty().addListener((obs, old, value) -> updateInfo(info, value));

        VBox form = new VBox(6,
                UiKit.field("Subscription", enrollment),
                info,
                UiKit.field("Amount", amount),
                UiKit.field("Method", method),
                UiKit.field("Note", note));

        if (enrollment.getValue() != null) {
            updateInfo(info, enrollment.getValue());
            amount.setText(String.format("%.2f", enrollment.getValue().getBalance()));
        }

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                Enrollment target = enrollment.getValue();
                if (target == null) {
                    throw new com.cse.sportsclub.exception.ValidationException(
                            "Subscription", "Select a subscription.");
                }
                double value = Validators.parseAmount(amount.getText());
                club.recordPayment(target.getEnrollmentId(), value, method.getValue(), note.getText());
                persist();
                refresh();
            } catch (ClubException ex) {
                UiKit.handle(UiKit.windowOf(this), ex);
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void updateInfo(Label info, Enrollment value) {
        if (value == null) {
            return;
        }
        info.setText(value.getMember().getFullName() + "  ·  " + value.getActivity().getName()
                + "  ·  balance " + UiKit.money(value.getBalance()));
    }
}
