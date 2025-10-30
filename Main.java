package com.example.caravoider;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        Game game = new Game(600, 800);
        Scene scene = new Scene(game.getRoot(), 600, 800);

        primaryStage.setTitle("Car Avoider");
        primaryStage.setScene(scene);
        primaryStage.show();

        game.start(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
