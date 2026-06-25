package org.example.university_student_helper.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.university_student_helper.model.user;
import org.example.university_student_helper.model.instructor;
import org.example.university_student_helper.service.UserService;
import org.example.university_student_helper.service.InstructorService;

import java.io.File;

public class Signup_interface {

    private File selectedIdCardFile = null;
    private File selectedFormalPhotoFile = null;
    private final UserService userService = new UserService();
    private final InstructorService instructorService = new InstructorService();

    public VBox createSignupScreen(Stage currentStage, Stage loginStage) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #ffffff;");

        Label titleLabel = new Label("Create Account");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));

        RadioButton studentRadio = new RadioButton("Student");
        studentRadio.setSelected(true);
        RadioButton instructorRadio = new RadioButton("Instructor");
        ToggleGroup roleGroup = new ToggleGroup();
        studentRadio.setToggleGroup(roleGroup);
        instructorRadio.setToggleGroup(roleGroup);

        HBox roleBox = new HBox(20, studentRadio, instructorRadio);
        roleBox.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setVgap(12);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        TextField nameField = new TextField();
        TextField userField = new TextField();
        TextField uniField = new TextField();
        TextField idOrNidField = new TextField();
        TextField emailField = new TextField();
        PasswordField passField = new PasswordField();
        PasswordField confirmPassField = new PasswordField();

        nameField.setPrefWidth(220);
        userField.setPrefWidth(220);
        uniField.setPrefWidth(220);
        idOrNidField.setPrefWidth(220);
        emailField.setPrefWidth(220);
        passField.setPrefWidth(220);
        confirmPassField.setPrefWidth(220);

        grid.add(new Label("Full Name:"), 0, 0);       grid.add(nameField, 1, 0);
        grid.add(new Label("Username:"), 0, 1);        grid.add(userField, 1, 1);
        grid.add(new Label("University:"), 0, 2);      grid.add(uniField, 1, 2);

        Label dynamicIdLabel = new Label("Student ID:");
        grid.add(dynamicIdLabel, 0, 3);                grid.add(idOrNidField, 1, 3);

        grid.add(new Label("Email:"), 0, 4);           grid.add(emailField, 1, 4);
        grid.add(new Label("Password:"), 0, 5);        grid.add(passField, 1, 5);
        grid.add(new Label("Confirm Password:"), 0, 6); grid.add(confirmPassField, 1, 6);

        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        Button btnUploadId = new Button("Choose File");
        Label lblIdStatus = new Label("No file chosen");
        lblIdStatus.setStyle("-fx-text-fill: gray; -fx-font-size: 12px;");
        HBox idUploadBox = new HBox(10, btnUploadId, lblIdStatus);
        idUploadBox.setAlignment(Pos.CENTER_LEFT);

        btnUploadId.setOnAction(e -> {
            File file = fileChooser.showOpenDialog(currentStage);
            if (file != null) {
                selectedIdCardFile = file;
                lblIdStatus.setText(file.getName());
                lblIdStatus.setStyle("-fx-text-fill: green;");
            }
        });

        Button btnUploadPhoto = new Button("Choose File");
        Label lblPhotoStatus = new Label("No file chosen");
        lblPhotoStatus.setStyle("-fx-text-fill: gray; -fx-font-size: 12px;");
        HBox photoUploadBox = new HBox(10, btnUploadPhoto, lblPhotoStatus);
        photoUploadBox.setAlignment(Pos.CENTER_LEFT);

        btnUploadPhoto.setOnAction(e -> {
            File file = fileChooser.showOpenDialog(currentStage);
            if (file != null) {
                selectedFormalPhotoFile = file;
                lblPhotoStatus.setText(file.getName());
                lblPhotoStatus.setStyle("-fx-text-fill: green;");
            }
        });

        grid.add(new Label("Upload ID Card:"), 0, 7);   grid.add(idUploadBox, 1, 7);
        grid.add(new Label("Upload Formal Photo:"), 0, 8); grid.add(photoUploadBox, 1, 8);

        Label subLabel = new Label("Preferred Subject:");
        TextField subField = new TextField();
        Label gitLabel = new Label("GitHub Link:");
        TextField gitField = new TextField();
        CheckBox underGradCheck = new CheckBox("Undergraduate Student");

        instructorRadio.setOnAction(e -> {
            dynamicIdLabel.setText("Student ID / NID:");
            if (!grid.getChildren().contains(subField)) {
                grid.add(subLabel, 0, 9);        grid.add(subField, 1, 9);
                grid.add(gitLabel, 0, 10);       grid.add(gitField, 1, 10);
                grid.add(underGradCheck, 1, 11);
            }
        });

        studentRadio.setOnAction(e -> {
            dynamicIdLabel.setText("Student ID:");
            grid.getChildren().removeAll(subLabel, subField, gitLabel, gitField, underGradCheck);
        });

        Button registerButton = new Button("Register");
        registerButton.setPrefWidth(180);
        registerButton.setPrefHeight(38);
        registerButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        registerButton.setOnAction(e -> {
            String fullName = nameField.getText();
            String username = userField.getText();
            String university = uniField.getText();
            String idOrNid = idOrNidField.getText();
            String email = emailField.getText();
            String password = passField.getText();
            String confirmPassword = confirmPassField.getText();

            if (fullName.isEmpty() || username.isEmpty() || university.isEmpty() || idOrNid.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.ERROR, "Validation Error", "Please fill up all the required fields.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showAlert(Alert.AlertType.ERROR, "Password Mismatch", "Passwords do not match! Please re-type correctly.");
                return;
            }

            if (selectedIdCardFile == null || selectedFormalPhotoFile == null) {
                showAlert(Alert.AlertType.ERROR, "Files Missing", "Please upload both your ID Card and Formal Photo.");
                return;
            }

            try {
                boolean success = false;

                if (studentRadio.isSelected()) {
                    user student = new user();
                    student.setFullName(fullName);
                    student.setUsername(username);
                    student.setUniversity(university);
                    student.setStudentId(idOrNid);
                    student.setEmail(email);
                    student.setFormalPicUrl(selectedFormalPhotoFile.getAbsolutePath());
                    student.setCardPicUrl(selectedIdCardFile.getAbsolutePath());
                    student.setCreatedAt(java.time.LocalDateTime.now());

                    success = userService.registerStudent(student, password);

                } else if (instructorRadio.isSelected()) {
                    instructor inst = new instructor();
                    inst.setFullName(fullName);
                    inst.setUsername(username);
                    inst.setUniversity(university);
                    inst.setIdOrNid(idOrNid);
                    inst.setEmail(email);
                    inst.setPreferredSubject(subField.getText());
                    inst.setGithubUrl(gitField.getText());
                    inst.setUndergraduate(underGradCheck.isSelected());
                    inst.setFormalPicUrl(selectedFormalPhotoFile.getAbsolutePath());
                    inst.setIdCardPicUrl(selectedIdCardFile.getAbsolutePath());
                    inst.setCreatedAt(java.time.LocalDateTime.now());

                    success = instructorService.registerInstructor(inst, password);
                }

                if (success) {
                    showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "Account created successfully for " + username);
                    currentStage.close();
                    loginStage.setMaximized(true);
                    loginStage.show();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Registration Failed", "Could not save data to the database.");
                }

            } catch (IllegalArgumentException ex) {
                showAlert(Alert.AlertType.ERROR, "Password Rules Error", ex.getMessage());
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "An error occurred while connecting to the database.");
                ex.printStackTrace();
            }
        });

        Hyperlink backToLogin = new Hyperlink("Already have an account? Log In");
        backToLogin.setOnAction(e -> {
            currentStage.close();
            loginStage.setMaximized(true);
            loginStage.show();
        });

        root.getChildren().addAll(titleLabel, roleBox, grid, registerButton, backToLogin);
        return root;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}