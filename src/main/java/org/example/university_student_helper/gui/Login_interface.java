package org.example.university_student_helper.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.example.university_student_helper.service.UserService;
import org.example.university_student_helper.service.InstructorService;
import org.example.university_student_helper.DAO.UserDAO;
import org.example.university_student_helper.DAO.InstructorDAO;
import org.example.university_student_helper.model.user;
import org.example.university_student_helper.model.instructor;

public class Login_interface {

    private final UserService userService = new UserService();
    private final InstructorService instructorService = new InstructorService();

    public BorderPane createLoginScreen(Stage currentStage) {
        BorderPane mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #f4f4f4;");

        HBox navBar = new HBox(25);
        navBar.setPadding(new Insets(15, 30, 15, 30));
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setStyle("-fx-background-color: #1E293B;");

        Label logoLabel = new Label("StudentHelper");
        logoLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        logoLabel.setStyle("-fx-text-fill: #F8FAFC;");

        Button btnResources = createNavButton("Free Resources");
        Button btnQuery = createNavButton("Query");
        Button btnContribution = createNavButton("Contribution");
        Button btnProject = createNavButton("Project");

        HBox spacer = new HBox();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        navBar.getChildren().addAll(logoLabel, spacer, btnResources, btnQuery, btnContribution, btnProject);
        mainLayout.setTop(navBar);

        VBox formContainer = new VBox(20);
        formContainer.setPadding(new Insets(30));
        formContainer.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Welcome Back");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #333;");

        Label roleLabel = new Label("Log in as:");
        roleLabel.setFont(Font.font("Arial", FontWeight.MEDIUM, 15));

        RadioButton studentRadio = new RadioButton("Student");
        studentRadio.setSelected(true);
        RadioButton instructorRadio = new RadioButton("Instructor");

        ToggleGroup roleGroup = new ToggleGroup();
        studentRadio.setToggleGroup(roleGroup);
        instructorRadio.setToggleGroup(roleGroup);

        HBox roleBox = new HBox(20, studentRadio, instructorRadio);
        roleBox.setAlignment(Pos.CENTER);

        GridPane formGrid = new GridPane();
        formGrid.setVgap(15);
        formGrid.setHgap(10);
        formGrid.setAlignment(Pos.CENTER);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(35);
        usernameField.setPrefWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(35);
        passwordField.setPrefWidth(250);

        formGrid.add(new Label("Username:"), 0, 0);
        formGrid.add(usernameField, 1, 0);
        formGrid.add(new Label("Password:"), 0, 1);
        formGrid.add(passwordField, 1, 1);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(200);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        // =========================================================================
        // 🛠️ লগইন বাটন অ্যাকশন লিসেনার (ফিক্সড অংশ)
        // =========================================================================
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Error", "Fields cannot be empty!");
                return;
            }

            if (studentRadio.isSelected()) {
                boolean success = userService.authenticateStudent(username, password);
                if (success) {
                    // ১. ডাটাবেজ থেকে স্টুডেন্টের অবজেক্ট তুলে আনা
                    UserDAO userDAO = new UserDAO();
                    user loggedInUser = userDAO.getUserByUsername(username);

                    if (loggedInUser != null) {
                        UserDashboard studentDashboard = new UserDashboard();
                        Stage dashboardStage = new Stage();

                        // 🛠️ ফিক্স: ড্যাশবোর্ডের মূল মেথড কল করে ডেটা পাস করা হলো
                        studentDashboard.showDashboard(dashboardStage, loggedInUser);

                        currentStage.close(); // লগইন পেজ বন্ধ
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Student data could not be fetched!");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Student Username or Password!");
                }
            } else if (instructorRadio.isSelected()) {
                boolean success = instructorService.authenticateInstructor(username, password);
                if (success) {
                    // ২. ডাটাবেজ থেকে ইনস্ট্রাক্টরের অবজেক্ট তুলে আনা
                    InstructorDAO instructorDAO = new InstructorDAO();
                    instructor loggedInInstructor = instructorDAO.getInstructorByUsername(username);

                    if (loggedInInstructor != null) {
                        InstructorDashboard instructorDashboard = new InstructorDashboard();
                        Stage dashboardStage = new Stage();

                        // 🛠️ ফিক্স: ইনস্ট্রাক্টর ড্যাশবোর্ডের মূল মেথড কল করে ডেটা পাস করা হলো
                        instructorDashboard.showDashboard(dashboardStage, loggedInInstructor);

                        currentStage.close(); // লগইন পেজ বন্ধ
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Instructor data could not be fetched!");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid Instructor Username or Password!");
                }
            }
        });

        Hyperlink signUpLink = new Hyperlink("Don't have an account? Sign Up");
        signUpLink.setFont(Font.font("Arial", 14));

        signUpLink.setOnAction(e -> {
            Stage signUpStage = new Stage();
            Signup_interface signupUI = new Signup_interface();
            Scene signupScene = new Scene(signupUI.createSignupScreen(signUpStage, currentStage));
            signUpStage.setScene(signupScene);
            signUpStage.setTitle("University Student Helper - Sign Up");
            signUpStage.setMaximized(true);
            currentStage.hide();
            signUpStage.show();
        });

        formContainer.getChildren().addAll(titleLabel, roleLabel, roleBox, formGrid, loginButton, signUpLink);
        mainLayout.setCenter(formContainer);

        return mainLayout;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");

        // মাউস হোভার ইফেক্ট
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-font-weight: bold;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 14px; -fx-font-weight: bold;"));

        // 🔒 লগইন ছাড়া বাটন ক্লিক করলে অ্যালার্ট দেখানোর লজিক
        btn.setOnAction(e -> {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Access Denied",
                    "You must log in first to access the '" + text + "' section!"
            );
        });

        return btn;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}