package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.PersistenceException;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

/** Main window: navigation sidebar, header bar and a swappable content area. */
public class MainView extends BorderPane {

    private final ClubManager club;
    private final PersistenceService store;
    private final User session;
    private final Stage stage;

    private final Map<String, BaseScreen> screens = new LinkedHashMap<>();
    private final Map<String, Button> buttons = new LinkedHashMap<>();
    private final BorderPane content = new BorderPane();
    private BaseScreen current;

    public MainView(ClubManager club, PersistenceService store, User session, Stage stage) {
        this.club = club;
        this.store = store;
        this.session = session;
        this.stage = stage;

        registerScreens();
        setLeft(buildSidebar());
        setTop(buildHeader());
        setCenter(content);
        showScreen("dashboard");

        stage.setOnCloseRequest(event -> {
            try {
                store.save(club);
            } catch (PersistenceException ignored) {
                // closing must not be blocked by a storage problem
            }
        });
    }

    private void registerScreens() {
        screens.put("dashboard", new DashboardView(club, store, session));
        screens.put("members", new MembersView(club, store, session));
        screens.put("coaches", new CoachesView(club, store, session));
        screens.put("activities", new ActivitiesView(club, store, session));
        screens.put("schedules", new SchedulesView(club, store, session));
        screens.put("enrollments", new EnrollmentsView(club, store, session));
        screens.put("payments", new PaymentsView(club, store, session));
        screens.put("reports", new ReportsView(club, store, session));
    }

    private VBox buildSidebar() {
        Label brand = new Label("SPORTS CLUB");
        brand.getStyleClass().add("sidebar-brand");
        Label caption = new Label("MANAGEMENT");
        caption.getStyleClass().add("sidebar-caption");

        VBox sidebar = new VBox(4, brand, caption);
        sidebar.getStyleClass().add("sidebar");

        addNav(sidebar, "dashboard", "Dashboard");
        addNav(sidebar, "members", "Members");
        addNav(sidebar, "coaches", "Coaches");
        addNav(sidebar, "activities", "Sports Activities");
        addNav(sidebar, "schedules", "Schedules");
        addNav(sidebar, "enrollments", "Subscriptions");
        addNav(sidebar, "payments", "Payments");

        Label caption2 = new Label("ANALYSIS");
        caption2.getStyleClass().add("sidebar-caption");
        sidebar.getChildren().add(caption2);
        addNav(sidebar, "reports", "Reports");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footnote = new Label("v1.0  ·  Java 21 + JavaFX");
        footnote.getStyleClass().add("sidebar-caption");
        sidebar.getChildren().addAll(spacer, footnote);
        return sidebar;
    }

    private void addNav(VBox sidebar, String key, String label) {
        Button button = new Button(label);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> showScreen(key));
        buttons.put(key, button);
        sidebar.getChildren().add(button);
    }

    private HBox buildHeader() {
        Label title = new Label("Sports Club Management System");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Members, coaches, activities, schedules and payments");
        subtitle.getStyleClass().add("header-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label user = new Label(session.getDisplayName());
        user.getStyleClass().add("header-title");
        Label role = new Label(session.getRole().getLabel());
        role.getStyleClass().add("header-subtitle");

        Button logout = new Button("Log out");
        logout.getStyleClass().add("button-secondary");
        logout.setOnAction(e -> {
            try {
                store.save(club);
            } catch (PersistenceException ex) {
                UiKit.error(stage, ex);
            }
            new LoginView(club, store).showOn(stage);
        });

        HBox header = new HBox(12, new VBox(1, title, subtitle), spacer,
                new VBox(0, user, role), logout);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(14, 24, 14, 24));
        return header;
    }

    private void showScreen(String key) {
        BaseScreen screen = screens.get(key);
        if (screen == null) {
            return;
        }
        buttons.forEach((name, button) -> {
            button.getStyleClass().remove("nav-button-active");
            if (name.equals(key)) {
                button.getStyleClass().add("nav-button-active");
            }
        });
        current = screen;
        screen.refresh();
        content.setCenter((Node) screen);
    }

    /** Reloads the visible screen after another screen changed shared data. */
    public void refreshCurrent() {
        if (current != null) {
            current.refresh();
        }
    }

    public void showOn(Stage stage) {
        Scene scene = new Scene(this, 1240, 780);
        if (LoginView.class.getResource("/styles/app.css") != null) {
            scene.getStylesheets().add(LoginView.stylesheet());
        }
        stage.setTitle("Sports Club Management System");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.show();
    }
}
