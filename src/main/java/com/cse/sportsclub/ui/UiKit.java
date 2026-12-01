package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.PersistenceException;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Shared JavaFX helpers: alerts, formatting and small form controls. */
public final class UiKit {

    private static final NumberFormat MONEY = NumberFormat.getNumberInstance(Locale.US);

    static {
        MONEY.setMinimumFractionDigits(2);
        MONEY.setMaximumFractionDigits(2);
    }

    private UiKit() {
    }

    /** Formats an amount as "1,250.00 EGP". */
    public static String money(double value) {
        return MONEY.format(value) + " EGP";
    }

    public static void error(Window owner, Throwable ex) {
        String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        alert(owner, Alert.AlertType.ERROR, "Operation failed", message);
    }

    public static void error(Window owner, String title, String message) {
        alert(owner, Alert.AlertType.ERROR, title, message);
    }

    public static void info(Window owner, String title, String message) {
        alert(owner, Alert.AlertType.INFORMATION, title, message);
    }

    public static void warn(Window owner, String title, String message) {
        alert(owner, Alert.AlertType.WARNING, title, message);
    }

    public static boolean confirm(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(title);
        alert.setHeaderText(title);
        if (owner != null) {
            alert.initOwner(owner);
        }
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }

    private static void alert(Window owner, Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.getDialogPane().setMinWidth(430);
        alert.showAndWait();
    }

    /** Called from event handlers: converts a checked exception into an alert. */
    public static void handle(Window owner, ClubException ex) {
        String title = ex instanceof PersistenceException ? "Storage problem" : "Invalid operation";
        error(owner, title, ex.getMessage());
    }

    public static Label formLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("form-label");
        return label;
    }

    public static VBox field(String labelText, Node control) {
        VBox box = new VBox(4, formLabel(labelText), control);
        VBox.setMargin(box, new Insets(0, 0, 6, 0));
        return box;
    }

    public static TextField textField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefWidth(280);
        return field;
    }

    public static <T> ComboBox<T> combo(List<T> items) {
        ComboBox<T> box = new ComboBox<>();
        box.getItems().setAll(items);
        box.setPrefWidth(280);
        return box;
    }

    public static Window windowOf(Node node) {
        return node.getScene() == null ? null : node.getScene().getWindow();
    }
}
