package com.cse.sportsclub.ui;

import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Read-only report of the whole club, exportable as a text file. */
public class ReportsView extends BaseScreen {

    private final TextArea output = new TextArea();
    private final Label status = new Label();

    public ReportsView(ClubManager club, PersistenceService store, User session) {
        super(club, store, session, "Reports",
                "One consolidated view of members, coaches, activities, schedules and money");

        output.setEditable(false);
        output.getStyleClass().add("report-area");
        output.setWrapText(false);

        init();
    }

    @Override
    protected void buildContent() {
        Button generate = new Button("Refresh report");
        generate.getStyleClass().add("button-primary");
        generate.setOnAction(e -> refresh());

        Button export = new Button("Export .txt");
        export.getStyleClass().add("button-secondary");
        export.setOnAction(e -> export());

        status.getStyleClass().add("hint-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, spacer, status, generate, export);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(output);
        card.getStyleClass().add("card");
        VBox.setVgrow(output, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(toolbar, card);
    }

    @Override
    public void refresh() {
        output.setText(club.buildTextReport());
        status.setText("Updated " + java.time.LocalTime.now().withNano(0));
    }

    private void export() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save report");
        chooser.setInitialFileName("sports-club-report.txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text file", "*.txt"));
        java.io.File target = chooser.showSaveDialog(UiKit.windowOf(this));
        if (target == null) {
            return;
        }
        try {
            Path path = target.toPath();
            Files.writeString(path, output.getText(), StandardCharsets.UTF_8);
            UiKit.info(UiKit.windowOf(this), "Report saved", "Written to " + path.toAbsolutePath());
        } catch (IOException ex) {
            UiKit.error(UiKit.windowOf(this), "Could not save", ex.getMessage());
        }
    }
}
