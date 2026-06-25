package org.example.university_student_helper.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.university_student_helper.model.instructor;

import java.io.File;

public class InstructorDashboard {

    public void showDashboard(Stage currentStage, instructor loggedInInstructor) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f8fafc;");

        HBox navBar = new HBox(20);
        navBar.setPadding(new Insets(15, 30, 15, 30));
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setStyle("-fx-background-color: #0F172A;");

        Label logoLabel = new Label("StudentHelper (Instructor)");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logoLabel.setStyle("-fx-text-fill: #F8FAFC;");

        Button btnResources = createNavButton("Free Resources");
        Button btnProject = createNavButton("Project");
        Button btnContribution = createNavButton("Contribution");
        Button btnQuery = createNavButton("Query");

        // 🛠️ পুরনো লাইনের পরিবর্তে ডাইনামিক ভিউ লোড করার লজিক যুক্ত করা হলো
        // পুরনো btnResources.setOnAction(e -> System.out.println(...)); এর জায়গায়:
        btnResources.setOnAction(e -> {
            FreeResourcesScreen screen = new FreeResourcesScreen();
            mainLayout.setCenter(screen.createFreeResourcesView(loggedInInstructor.getId(), "INSTRUCTOR"));
        });
        btnProject.setOnAction(e -> System.out.println("Project Clicked!"));
        btnQuery.setOnAction(e -> System.out.println("Query Clicked!"));

        // 🎯 Contribution বাটনে ক্লিক করলে মাঝখানের স্ক্রিনে কন্ট্রিবিউশন ভিউটি লোড হবে
        btnContribution.setOnAction(e -> {
            ContributionScreen contributionScreen = new ContributionScreen();
            mainLayout.setCenter(contributionScreen.createContributionView(loggedInInstructor.getId(), "INSTRUCTOR"));
        });

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnAccount = new Button("Your Account");
        btnAccount.setStyle("-fx-background-color: #10B981; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
        btnAccount.setPadding(new Insets(8, 15, 8, 15));
        btnAccount.setOnAction(e -> showProfileModal(currentStage, loggedInInstructor));

        Button btnLogout = new Button("Log Out");
        btnLogout.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
        btnLogout.setPadding(new Insets(8, 15, 8, 15));

        btnLogout.setOnAction(e -> {
            Login_interface loginUI = new Login_interface();
            Stage loginStage = new Stage();

            Scene loginScene = new Scene(loginUI.createLoginScreen(loginStage));
            loginStage.setScene(loginScene);
            loginStage.setTitle("University Student Helper - Login");
            loginStage.setMaximized(true);

            currentStage.close();
            loginStage.show();
        });

        navBar.getChildren().addAll(logoLabel, btnResources, btnProject, btnContribution, btnQuery, spacer, btnAccount, btnLogout);
        mainLayout.setTop(navBar);

        // সেন্ট্রাল এরিয়া (ডিফল্ট স্বাগতম বার্তা)
        VBox contentArea = new VBox(20);
        contentArea.setPadding(new Insets(40));
        contentArea.setAlignment(Pos.CENTER);

        Label welcomeLabel = new Label("Hello, Instructor " + loggedInInstructor.getFullName() + "!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        welcomeLabel.setStyle("-fx-text-fill: #0F172A;");

        Label subLabel = new Label("Welcome to your management dashboard. Here you can guide students and share expert resources.");
        subLabel.setFont(Font.font("Arial", 16));
        subLabel.setStyle("-fx-text-fill: #64748B;");

        contentArea.getChildren().addAll(welcomeLabel, subLabel);
        mainLayout.setCenter(contentArea);

        Scene scene = new Scene(mainLayout);
        currentStage.setScene(scene);
        currentStage.setTitle("Instructor Dashboard - " + loggedInInstructor.getUsername());
        currentStage.setMaximized(true);
        currentStage.show();
    }

    private void showProfileModal(Stage ownerStage, instructor loggedInInstructor) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(ownerStage);
        modal.setTitle("Instructor Profile Account");

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #ffffff;");

        ImageView profileImageView = new ImageView();
        profileImageView.setFitWidth(150);
        profileImageView.setFitHeight(150);
        profileImageView.setPreserveRatio(true);

        try {
            if (loggedInInstructor.getFormalPicUrl() != null && !loggedInInstructor.getFormalPicUrl().isEmpty()) {
                File file = new File(loggedInInstructor.getFormalPicUrl());
                if (file.exists()) {
                    profileImageView.setImage(new Image(file.toURI().toString()));
                } else {
                    profileImageView.setImage(new Image("https://via.placeholder.com/150"));
                }
            } else {
                profileImageView.setImage(new Image("https://via.placeholder.com/150"));
            }
        } catch (Exception e) {
            profileImageView.setImage(new Image("https://via.placeholder.com/150"));
        }

        GridPane infoGrid = new GridPane();
        infoGrid.setVgap(12);
        infoGrid.setHgap(15);
        infoGrid.setAlignment(Pos.CENTER);

        infoGrid.add(createBoldLabel("Full Name:"), 0, 0);
        infoGrid.add(new Label(loggedInInstructor.getFullName()), 1, 0);

        infoGrid.add(createBoldLabel("Username:"), 0, 1);
        infoGrid.add(new Label(loggedInInstructor.getUsername()), 1, 1);

        infoGrid.add(createBoldLabel("University:"), 0, 2);
        infoGrid.add(new Label(loggedInInstructor.getUniversity()), 1, 2);

        infoGrid.add(createBoldLabel("ID / NID:"), 0, 3);
        infoGrid.add(new Label(loggedInInstructor.getIdOrNid()), 1, 3);

        infoGrid.add(createBoldLabel("Preferred Subject:"), 0, 4);
        infoGrid.add(new Label(loggedInInstructor.getPreferredSubject()), 1, 4);

        infoGrid.add(createBoldLabel("GitHub:"), 0, 5);
        infoGrid.add(new Label(loggedInInstructor.getGithubUrl()), 1, 5);

        infoGrid.add(createBoldLabel("Undergraduate:"), 0, 6);
        infoGrid.add(new Label(loggedInInstructor.isUndergraduate() ? "Yes" : "No"), 1, 6);

        infoGrid.add(createBoldLabel("Email:"), 0, 7);
        infoGrid.add(new Label(loggedInInstructor.getEmail()), 1, 7);

        Button btnClose = new Button("Close");
        btnClose.setPrefWidth(100);
        btnClose.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnClose.setOnAction(e -> modal.close());

        layout.getChildren().addAll(profileImageView, infoGrid, btnClose);

        Scene scene = new Scene(layout, 450, 550);
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-font-weight: bold;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold;"));
        return btn;
    }

    private Label createBoldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        return label;
    }
}