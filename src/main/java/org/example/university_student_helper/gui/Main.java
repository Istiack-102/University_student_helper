package org.example.university_student_helper.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        Login_interface loginUI = new Login_interface();
        Scene scene = new Scene(loginUI.createLoginScreen(primaryStage));

        primaryStage.setTitle("University Student Helper - Login");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}