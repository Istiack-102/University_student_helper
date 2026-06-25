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
import org.example.university_student_helper.model.user;

import java.io.File;

public class UserDashboard {

    public void showDashboard(Stage currentStage, user loggedInUser) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f1f5f9;");

        HBox navBar = new HBox(20);
        navBar.setPadding(new Insets(15, 30, 15, 30));
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setStyle("-fx-background-color: #1E293B;");

        Label logoLabel = new Label("StudentHelper");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        logoLabel.setStyle("-fx-text-fill: #F8FAFC;");

        Button btnResources = createNavButton("Free Resources");
        Button btnProject = createNavButton("Project");
        Button btnContribution = createNavButton("Contribution");
        Button btnQuery = createNavButton("Query");

        btnResources.setOnAction(e -> {
            FreeResourcesScreen screen = new FreeResourcesScreen();
            mainLayout.setCenter(screen.createFreeResourcesView(loggedInUser.getId(), "STUDENT"));
        });
        btnProject.setOnAction(e -> System.out.println("Project Clicked!"));
        btnContribution.setOnAction(e -> {
            ContributionScreen contributionScreen = new ContributionScreen();

            mainLayout.setCenter(contributionScreen.createContributionView(loggedInUser.getId(), "STUDENT"));
        });
        btnQuery.setOnAction(e -> System.out.println("Query Clicked!"));

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);


        Button btnAccount = new Button("Your Account");
        btnAccount.setStyle("-fx-background-color: #38BDF8; -fx-text-fill: #1E293B; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
        btnAccount.setPadding(new Insets(8, 16, 8, 16));
        btnAccount.setOnAction(e -> showProfileModal(currentStage, loggedInUser));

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

        VBox contentArea = new VBox(15);
        contentArea.setAlignment(Pos.CENTER);
        contentArea.setPadding(new Insets(40));

        Label welcomeLabel = new Label("Hello, " + loggedInUser.getFullName() + "!");
        welcomeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 36));
        welcomeLabel.setStyle("-fx-text-fill: #0F172A;");

        Label subLabel = new Label("Welcome to your University Student Helper dashboard.");
        subLabel.setFont(Font.font("Arial", 18));
        subLabel.setStyle("-fx-text-fill: #475569;");

        contentArea.getChildren().addAll(welcomeLabel, subLabel);
        mainLayout.setCenter(contentArea);

        Scene scene = new Scene(mainLayout);
        currentStage.setScene(scene);
        currentStage.setTitle("Student Dashboard - " + loggedInUser.getUsername());
        currentStage.setMaximized(true);
        currentStage.show();
    }
    private void showProfileModal(Stage ownerStage, user loggedInUser) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.initOwner(ownerStage);
        modal.setTitle("Your Account Profile");

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #ffffff;");

        ImageView profileImageView = new ImageView();
        profileImageView.setFitWidth(140);
        profileImageView.setFitHeight(140);
        profileImageView.setPreserveRatio(true);

        try {
            if (loggedInUser.getFormalPicUrl() != null && !loggedInUser.getFormalPicUrl().isEmpty()) {
                File file = new File(loggedInUser.getFormalPicUrl());
                if (file.exists()) {
                    profileImageView.setImage(new Image(file.toURI().toString()));
                } else {
                    profileImageView.setImage(new Image("https://via.placeholder.com/140"));
                }
            } else {
                profileImageView.setImage(new Image("https://via.placeholder.com/140"));
            }
        } catch (Exception e) {
            profileImageView.setImage(new Image("https://via.placeholder.com/140"));
        }

        profileImageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 0);");

        GridPane infoGrid = new GridPane();
        infoGrid.setVgap(12);
        infoGrid.setHgap(15);
        infoGrid.setAlignment(Pos.CENTER);

        infoGrid.add(createBoldLabel("Full Name:"), 0, 0);
        infoGrid.add(new Label(loggedInUser.getFullName()), 1, 0);

        infoGrid.add(createBoldLabel("Username:"), 0, 1);
        infoGrid.add(new Label(loggedInUser.getUsername()), 1, 1);

        infoGrid.add(createBoldLabel("University:"), 0, 2);
        infoGrid.add(new Label(loggedInUser.getUniversity()), 1, 2);

        infoGrid.add(createBoldLabel("Student ID:"), 0, 3);
        infoGrid.add(new Label(loggedInUser.getStudentId()), 1, 3); // ✅ আপনার রিকোয়েস্ট অনুযায়ী getStudentId() রাখা হলো

        infoGrid.add(createBoldLabel("Email:"), 0, 4);
        infoGrid.add(new Label(loggedInUser.getEmail()), 1, 4);

        Button btnClose = new Button("Close");
        btnClose.setPrefWidth(100);
        btnClose.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnClose.setOnAction(e -> modal.close());

        layout.getChildren().addAll(profileImageView, infoGrid, btnClose);

        Scene scene = new Scene(layout, 420, 480);
        modal.setScene(scene);
        modal.setResizable(false);
        modal.showAndWait();
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-font-weight: bold;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-font-size: 14px; -fx-font-weight: bold;"));
        return btn;
    }

    private Label createBoldLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        label.setStyle("-fx-text-fill: #334155;");
        return label;
    }
}