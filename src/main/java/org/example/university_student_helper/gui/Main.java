package org.example.university_student_helper.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        Login_interface loginUI = new Login_interface();

        // ফুল স্ক্রিনের জন্য নির্দিষ্ট কোনো সাইড (যেমন ৪০০x৪৫০) না দিয়ে Scene তৈরি করা হয়েছে
        Scene scene = new Scene(loginUI.createLoginScreen(primaryStage));

        primaryStage.setTitle("University Student Helper - Login");
        primaryStage.setScene(scene);

        // উইন্ডোটি ওপেন হওয়ার সময়ই ম্যাক্সিমাইজড (ফুল স্ক্রিন) হবে
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}