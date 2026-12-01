package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.model.Member;
import com.cse.sportsclub.model.MemberStatus;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.event.ActionEvent;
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

import java.time.LocalDate;
import java.util.List;

/** Member roster: search, create, edit and remove members. */
public class MembersView extends BaseScreen {

    private final TableView<Member> table = new TableView<>();
    private final TextField search = UiKit.textField("Search by name, id or e-mail");
    private final Label counter = new Label();

    public MembersView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Members",
                "Register new members, update their details and keep the roster clean");

        table.getColumns().addAll(
                TableUtils.text("ID", Member::getId, 70),
                TableUtils.text("Full name", Member::getFullName, 190),
                TableUtils.text("E-mail", Member::getEmail, 210),
                TableUtils.text("Phone", Member::getPhone, 120),
                TableUtils.text("Status", m -> m.getStatus().toString(), 95),
                TableUtils.text("Joined", m -> m.getJoinDate().toString(), 105));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No member matches the current filter."));

        init();
    }

    @Override
    protected void buildContent() {
        Button add = new Button("Add member");
        add.getStyleClass().add("button-primary");
        add.setOnAction(e -> openForm(null));

        Button edit = new Button("Edit");
        edit.getStyleClass().add("button-secondary");
        edit.setOnAction(e -> {
            Member selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a member in the table first.");
                return;
            }
            openForm(selected);
        });

        Button remove = new Button("Delete");
        remove.getStyleClass().add("button-danger");
        remove.setOnAction(e -> deleteSelected());

        counter.getStyleClass().add("hint-text");
        search.setPrefWidth(260);
        search.textProperty().addListener((obs, old, value) -> reload());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, search, spacer, counter, add, edit, remove);
        toolbar.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox card = new VBox(table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    private void reload() {
        List<Member> members = club.findMembersByName(search.getText());
        table.getItems().setAll(members);
        counter.setText(members.size() + " member(s)");
    }

    @Override
    public void refresh() {
        reload();
    }

    private void openForm(Member existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "New member" : "Edit member " + existing.getId());
        dialog.initOwner(UiKit.windowOf(this));

        TextField name = UiKit.textField("e.g. Omar Khaled");
        TextField email = UiKit.textField("name@mail.com");
        TextField phone = UiKit.textField("01000000000");
        ComboBox<MemberStatus> status = UiKit.combo(List.of(MemberStatus.values()));

        if (existing != null) {
            name.setText(existing.getFullName());
            email.setText(existing.getEmail());
            phone.setText(existing.getPhone());
            status.setValue(existing.getStatus());
        } else {
            status.setValue(MemberStatus.ACTIVE);
        }

        VBox form = new VBox(6,
                UiKit.field("Full name", name),
                UiKit.field("E-mail", email),
                UiKit.field("Phone", phone),
                UiKit.field("Status", status));

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().getStylesheets().add(LoginView.stylesheet());

        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                if (existing == null) {
                    club.addMember(name.getText(), email.getText(), phone.getText(), LocalDate.now());
                } else {
                    club.updateMember(existing, name.getText(), email.getText(), phone.getText(),
                            status.getValue());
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

    private void deleteSelected() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiKit.warn(UiKit.windowOf(this), "Nothing selected", "Select a member in the table first.");
            return;
        }
        if (!requireAdmin("delete members")) {
            return;
        }
        if (!UiKit.confirm(UiKit.windowOf(this), "Delete member",
                "Delete " + selected.getFullName() + " permanently?")) {
            return;
        }
        runSafely(() -> {
            club.removeMember(selected.getId());
            persist();
            reload();
        });
    }
}
