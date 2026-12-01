package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.ClubException;
import com.cse.sportsclub.exception.PersistenceException;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Common frame of every screen: a title block on top, the screen body below,
 * and the shared access to the business layer and the data file.
 *
 * <p>Subclasses must call {@link #init()} at the end of their constructor, so
 * their own fields exist before the body is built.</p>
 */
public abstract class BaseScreen extends VBox {

    protected final ClubManager club;
    protected final PersistenceService store;
    protected final User session;

    protected BaseScreen(ClubManager club, PersistenceService store, User session,
                         String title, String subtitle) {
        this.club = club;
        this.store = store;
        this.session = session;

        setSpacing(14);
        setPadding(new Insets(22, 26, 22, 26));
        setFillWidth(true);

        Label heading = new Label(title);
        heading.getStyleClass().add("page-title");
        Label caption = new Label(subtitle);
        caption.getStyleClass().add("page-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        getChildren().add(new HBox(12, new VBox(2, heading, caption), spacer));
    }

    /** Builds the body of the screen; call it once at the end of the subclass constructor. */
    protected final void init() {
        buildContent();
        refresh();
    }

    /** Builds the body of the screen. */
    protected abstract void buildContent();

    /** Reloads the data shown on screen. */
    public abstract void refresh();

    /** Writes the current state of the club to disk. */
    protected void persist() {
        try {
            store.save(club);
        } catch (PersistenceException ex) {
            UiKit.error(UiKit.windowOf(this), ex);
        }
    }

    /** Runs a business operation and reports any {@link ClubException} on screen. */
    protected void runSafely(Operation operation) {
        try {
            operation.run();
        } catch (ClubException ex) {
            UiKit.handle(UiKit.windowOf(this), ex);
        }
    }

    protected boolean isAdmin() {
        return session != null && session.isAdmin();
    }

    protected boolean requireAdmin(String action) {
        if (isAdmin()) {
            return true;
        }
        UiKit.warn(UiKit.windowOf(this), "Permission denied",
                "Only an administrator can " + action + ".");
        return false;
    }

    protected Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    /** A unit of work that may fail with a business exception. */
    @FunctionalInterface
    protected interface Operation {
        void run() throws ClubException;
    }
}
