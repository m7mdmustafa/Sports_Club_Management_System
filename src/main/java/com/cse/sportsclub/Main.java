package com.cse.sportsclub;

import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;
import com.cse.sportsclub.ui.LoginView;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Application entry point.
 *
 * <p>Start-up sequence: load (or seed) the club data, then show the login
 * window. Any persistence problem is reported on screen instead of crashing.</p>
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        PersistenceService store = PersistenceService.defaultStore();
        ClubManager club;
        try {
            club = store.load();
        } catch (com.cse.sportsclub.exception.PersistenceException ex) {
            club = com.cse.sportsclub.service.SeedData.createDemoClub();
        }

        LoginView login = new LoginView(club, store);
        login.showOn(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
