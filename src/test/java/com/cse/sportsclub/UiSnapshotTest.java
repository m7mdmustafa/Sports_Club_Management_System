package com.cse.sportsclub;

import com.cse.sportsclub.model.Role;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;
import com.cse.sportsclub.service.SeedData;
import com.cse.sportsclub.ui.ActivitiesView;
import com.cse.sportsclub.ui.BaseScreen;
import com.cse.sportsclub.ui.CoachesView;
import com.cse.sportsclub.ui.DashboardView;
import com.cse.sportsclub.ui.EnrollmentsView;
import com.cse.sportsclub.ui.MembersView;
import com.cse.sportsclub.ui.PaymentsView;
import com.cse.sportsclub.ui.ReportsView;
import com.cse.sportsclub.ui.SchedulesView;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Renders every screen to docs/screenshots/*.png so the layout can be reviewed
 * without starting the application by hand.
 * Run with: java --module-path lib --add-modules javafx.controls,javafx.swing \
 *                -cp "out/classes;out/test-classes" com.cse.sportsclub.UiSnapshotTest
 */
public class UiSnapshotTest extends Application {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 800;

    private static final String[] NAMES = {
            "dashboard", "members", "coaches", "activities",
            "schedules", "enrollments", "payments", "reports"
    };

    private final ClubManager club = SeedData.createDemoClub();
    private final PersistenceService store = new PersistenceService(Path.of("out", "snapshot.dat"));
    private final User admin = new User("admin", "-", "Club Administrator", Role.ADMIN);

    private List<BaseScreen> screens = List.of();
    private int index;

    @Override
    public void start(Stage stage) throws Exception {
        Files.createDirectories(Path.of("docs", "screenshots"));
        screens = List.of(
                new DashboardView(club, store, admin),
                new MembersView(club, store, admin),
                new CoachesView(club, store, admin),
                new ActivitiesView(club, store, admin),
                new SchedulesView(club, store, admin),
                new EnrollmentsView(club, store, admin),
                new PaymentsView(club, store, admin),
                new ReportsView(club, store, admin));

        String css = UiSnapshotTest.class.getResource("/styles/app.css").toExternalForm();
        stage.setWidth(WIDTH);
        stage.setHeight(HEIGHT);
        stage.show();
        captureNext(stage, css);
    }

    private void captureNext(Stage stage, String css) {
        if (index >= screens.size()) {
            Platform.exit();
            return;
        }
        BaseScreen screen = screens.get(index);
        Scene scene = new Scene(screen, WIDTH, HEIGHT - 40);
        scene.getStylesheets().add(css);
        stage.setScene(scene);

        PauseTransition wait = new PauseTransition(Duration.millis(650));
        wait.setOnFinished(e -> {
            try {
                WritableImage image = scene.snapshot(null);
                File target = new File("docs/screenshots/" + NAMES[index] + ".png");
                ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", target);
                System.out.println("captured " + target.getPath());
            } catch (Exception ex) {
                System.out.println("FAILED " + NAMES[index] + ": " + ex);
            }
            index++;
            captureNext(stage, css);
        });
        wait.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
