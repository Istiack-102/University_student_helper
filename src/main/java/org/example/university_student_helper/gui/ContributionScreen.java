package org.example.university_student_helper.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.university_student_helper.DAO.ResourceDAO;
import org.example.university_student_helper.model.Resource;

import java.io.File;

public class ContributionScreen {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private TableView<Resource> tableView;
    private ObservableList<Resource> masterData;

    // গ্লোবাল ফিল্ড হিসেবে ডিক্লেয়ার করা হলো যাতে সব মেথড থেকে অ্যাক্সেস করা যায়
    private ComboBox<String> cmbScope, cmbDept, cmbCourse, cmbType;

    public VBox createContributionView(int uploaderId, String uploaderRole) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8fafc;");

        // Header
        HBox headerRow = new HBox();
        Label titleLabel = new Label("📢 Resources Hub & Contributions");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        HBox spacer = new HBox(); HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnUploadNew = new Button("+ Upload New Resource");
        btnUploadNew.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnUploadNew.setOnAction(e -> openUploadModal(uploaderId, uploaderRole));
        headerRow.getChildren().addAll(titleLabel, spacer, btnUploadNew);

        // Filters
        HBox filterRow = new HBox(12);
        cmbScope = new ComboBox<>(); cmbScope.getItems().addAll("ALL RESOURCES", "MY CONTRIBUTIONS"); cmbScope.setValue("MY CONTRIBUTIONS");
        cmbDept = new ComboBox<>(); cmbDept.setPromptText("Select Dept"); cmbDept.setEditable(true);
        cmbCourse = new ComboBox<>(); cmbCourse.setPromptText("Select Course"); cmbCourse.setEditable(true); cmbCourse.setDisable(true);
        cmbType = new ComboBox<>(); cmbType.setPromptText("Select Type"); cmbType.setEditable(true);
        ObservableList<String> allTypes = FXCollections.observableArrayList("ALL", "PDF", "NOTE", "VIDEO_LINK");
        cmbType.setItems(allTypes); cmbType.setValue("ALL");
        Button btnClearFilter = new Button("🔄 Reset");

        filterRow.getChildren().addAll(new Label("View:"), cmbScope, new Label("Dept:"), cmbDept, new Label("Course:"), cmbCourse, new Label("Type:"), cmbType, btnClearFilter);

        // Table
        tableView = new TableView<>();
        tableView.getColumns().addAll(
                createCol("Title", "title", 180), createCol("Dept", "deptCode", 80),
                createCol("Course", "courseCode", 100), createCol("Type", "resourceType", 100),
                createCol("Resource Link", "fileOrLinkUrl", 220), createCol("Avg Rating", "averageRating", 100)
        );

        // Listeners
        cmbScope.setOnAction(e -> filterTableData(uploaderId, uploaderRole));
        cmbDept.setOnAction(e -> {
            String dept = cmbDept.getValue();
            if (dept != null) {
                cmbCourse.setItems(FXCollections.observableArrayList(resourceDAO.getCoursesByDepartment(dept)));
                cmbCourse.setDisable(false);
            }
            filterTableData(uploaderId, uploaderRole);
        });
        cmbCourse.setOnAction(e -> filterTableData(uploaderId, uploaderRole));
        cmbType.setOnAction(e -> filterTableData(uploaderId, uploaderRole));
        btnClearFilter.setOnAction(e -> {
            cmbScope.setValue("MY CONTRIBUTIONS"); cmbDept.setValue(null); cmbCourse.setValue(null); cmbType.setValue("ALL");
            filterTableData(uploaderId, uploaderRole);
        });

        // Init
        cmbDept.setItems(FXCollections.observableArrayList(resourceDAO.getAllDepartments()));
        filterTableData(uploaderId, uploaderRole);

        root.getChildren().addAll(headerRow, filterRow, tableView);
        return root;
    }

    private void filterTableData(int uploaderId, String uploaderRole) {
        String scope = cmbScope.getValue();
        String dept = cmbDept.getValue();
        String course = cmbCourse.getValue();
        String type = cmbType.getValue();

        // ডাইনামিক ডেটা সোর্স
        if ("MY CONTRIBUTIONS".equalsIgnoreCase(scope)) {
            masterData = FXCollections.observableArrayList(resourceDAO.getMyContent(uploaderId, uploaderRole));
        } else {
            masterData = FXCollections.observableArrayList(resourceDAO.getAllGlobalResources());
        }

        ObservableList<Resource> filtered = FXCollections.observableArrayList();
        for (Resource res : masterData) {
            boolean mDept = (dept == null || dept.isEmpty() || res.getDeptCode().equalsIgnoreCase(dept));
            boolean mCourse = (course == null || course.isEmpty() || res.getCourseCode().equalsIgnoreCase(course));
            boolean mType = (type == null || "ALL".equalsIgnoreCase(type) || res.getResourceType().equalsIgnoreCase(type));
            if (mDept && mCourse && mType) filtered.add(res);
        }
        tableView.setItems(filtered);
    }

    private TableColumn<Resource, ?> createCol(String title, String prop, int width) {
        TableColumn<Resource, ?> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(prop));
        col.setPrefWidth(width);
        return col;
    }

    private void openUploadModal(int uploaderId, String uploaderRole) {
        Stage modal = new Stage();
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle("Upload New Resource");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(15);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        TextField txtTitle = new TextField();
        txtTitle.setPromptText("Enter resource title");
        TextArea txtDesc = new TextArea();
        txtDesc.setPromptText("Enter details...");
        txtDesc.setPrefRowCount(3);

        ComboBox<String> cmbDept = new ComboBox<>();
        cmbDept.setEditable(true);
        cmbDept.setPromptText("Type or Select Dept");
        cmbDept.setPrefWidth(250);

        ComboBox<String> cmbCourse = new ComboBox<>();
        cmbCourse.setEditable(true);
        cmbCourse.setPromptText("Type or Select Course");
        cmbCourse.setPrefWidth(250);
        cmbCourse.setDisable(true);

        ComboBox<String> cmbType = new ComboBox<>();
        cmbType.getItems().addAll("PDF", "NOTE", "VIDEO_LINK");
        cmbType.setValue("PDF");
        cmbType.setPrefWidth(250);

        Label lblUrl = new Label("Link/URL:");
        TextField txtUrl = new TextField();
        txtUrl.setPromptText("https://youtube.com/... or link");

        Label lblFile = new Label("Choose File:");
        Button btnChooseFile = new Button("📂 Browse File");
        btnChooseFile.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #334155; -fx-cursor: hand;");
        Label lblFileName = new Label("No file selected");
        lblFileName.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic;");

        final File[] selectedFile = {null};

        HBox fileBox = new HBox(10);
        fileBox.setAlignment(Pos.CENTER_LEFT);
        fileBox.getChildren().addAll(btnChooseFile, lblFileName);

        btnChooseFile.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Document");
            fileChooser.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Allowed Files", "*.pdf", "*.docx", "*.txt", "*.png", "*.jpg")
            );
            File file = fileChooser.showOpenDialog(modal);
            if (file != null) {
                selectedFile[0] = file;
                lblFileName.setText(file.getName());
            }
        });

        grid.add(new Label("Department:"), 0, 0); grid.add(cmbDept, 1, 0);
        grid.add(new Label("Course:"), 0, 1); grid.add(cmbCourse, 1, 1);
        grid.add(new Label("Resource Type:"), 0, 2); grid.add(cmbType, 1, 2);
        grid.add(new Label("Title:"), 0, 3); grid.add(txtTitle, 1, 3);
        grid.add(new Label("Description:"), 0, 4); grid.add(txtDesc, 1, 4);

        grid.add(lblFile, 0, 5); grid.add(fileBox, 1, 5);
        grid.add(lblUrl, 0, 6); grid.add(txtUrl, 1, 6);

        lblUrl.setVisible(false);
        txtUrl.setVisible(false);

        cmbType.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("VIDEO_LINK".equals(newVal)) {
                lblFile.setVisible(false);
                fileBox.setVisible(false);
                lblUrl.setVisible(true);
                txtUrl.setVisible(true);
            } else {
                lblFile.setVisible(true);
                fileBox.setVisible(true);
                lblUrl.setVisible(false);
                txtUrl.setVisible(false);
            }
        });

        ObservableList<String> allDepts = FXCollections.observableArrayList(resourceDAO.getAllDepartments());
        cmbDept.setItems(allDepts);
        makeSearchable(cmbDept, allDepts);

        cmbDept.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && allDepts.contains(newValue)) {
                ObservableList<String> associatedCourses = FXCollections.observableArrayList(resourceDAO.getCoursesByDepartment(newValue));
                cmbCourse.setItems(associatedCourses);
                cmbCourse.setDisable(false);
                makeSearchable(cmbCourse, associatedCourses);
            }
        });

        Button btnSubmit = new Button("Submit Upload");
        btnSubmit.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        btnSubmit.setOnAction(e -> {
            String selectedDept = cmbDept.getValue();
            String selectedCourse = cmbCourse.getValue();
            String resourceType = cmbType.getValue();

            if (selectedDept == null || selectedDept.trim().isEmpty() ||
                    selectedCourse == null || selectedCourse.trim().isEmpty() ||
                    txtTitle.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Mandatory fields cannot be empty!");
                alert.show();
                return;
            }

            String finalUrlOrPath = "";
            if ("VIDEO_LINK".equals(resourceType)) {
                if (txtUrl.getText().isEmpty()) {
                    new Alert(Alert.AlertType.WARNING, "Please insert the Video URL!").show();
                    return;
                }
                finalUrlOrPath = txtUrl.getText();
            } else {
                if (selectedFile[0] == null) {
                    new Alert(Alert.AlertType.WARNING, "Please browse and choose a file!").show();
                    return;
                }
                finalUrlOrPath = selectedFile[0].getAbsolutePath();
            }

            // 🎯 ফিক্স: ইনডেক্স মেথড বাদ দিয়ে সরাসরি DAO থেকে নিখুঁত ডাটাবেজ আইডি তুলে আনা
            int deptId = resourceDAO.getDepartmentIdByName(selectedDept);
            int courseId = resourceDAO.getCourseIdByName(selectedCourse);

            // যদি টাইপিংয়ের কারণে ডাটাবেজে ভুল নাম সাবমিট করতে যায়
            if (deptId == -1 || courseId == -1) {
                new Alert(Alert.AlertType.ERROR, "Selected Department or Course is invalid! Please select from the list.").show();
                return;
            }

            boolean success = resourceDAO.uploadResource(deptId, courseId, uploaderId, uploaderRole,
                    txtTitle.getText(), txtDesc.getText(), resourceType, finalUrlOrPath);

            if (success) {
                modal.close();

                // সঠিক লাইনটি হবে এটি:
                filterTableData(uploaderId, uploaderRole);

                // প্রয়োজনে scope রিসেট করতে চাইলে এটি যোগ করতে পারেন:
                cmbScope.setValue("MY CONTRIBUTIONS");
            } else {
                new Alert(Alert.AlertType.ERROR, "Upload failed! Database issue.").show();
            }
        });

        grid.add(btnSubmit, 1, 7);
        Scene scene = new Scene(grid, 500, 520);
        modal.setScene(scene);
        modal.showAndWait();
    }

    // 🛠️ সম্পূর্ণ ফিক্সড এবং লুপ-প্রুফ সাজেস্ট باکس টাইপিং ফিল্টারিং মেথড (StackOverflow ফিক্স)
    private void makeSearchable(ComboBox<String> comboBox, ObservableList<String> originalItems) {
        final boolean[] isUpdating = {false};

        comboBox.getEditor().textProperty().addListener((observable, oldValue, newValue) -> {
            if (isUpdating[0]) return;

            if (newValue == null || newValue.isEmpty()) {
                isUpdating[0] = true;
                comboBox.setItems(originalItems);
                isUpdating[0] = false;
            } else {
                ObservableList<String> filteredList = FXCollections.observableArrayList();
                for (String item : originalItems) {
                    if (item.toLowerCase().contains(newValue.toLowerCase())) {
                        filteredList.add(item);
                    }
                }

                isUpdating[0] = true;
                comboBox.setItems(filteredList);
                isUpdating[0] = false;

                if (!filteredList.isEmpty()) {
                    Platform.runLater(comboBox::show);
                }
            }
        });
    }

    // 🛠️ ফিক্স: লোকাল ফাইল এবং ওয়েব লিংক উভয়কেই ওপেকের (Opaque) এরর ছাড়া নিরাপদে ওপেন করার মেথড
    private void openResourceLink(String pathOrUrl) {
        if (pathOrUrl == null || pathOrUrl.trim().isEmpty()) {
            return;
        }

        try {
            // 🌐 যদি এটি একটি ইন্টারনেট ওয়েব লিংক হয় (যেমন YouTube, Drive, Link)
            if (pathOrUrl.toLowerCase().startsWith("http://") || pathOrUrl.toLowerCase().startsWith("https://")) {
                if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(pathOrUrl));
                }
            }
            // 📂 যদি এটি উইন্ডোজের লোকাল ফাইল পাথ হয় (যেমন C:\Users\...)
            else {
                File file = new File(pathOrUrl);
                if (file.exists()) {
                    if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                        java.awt.Desktop.getDesktop().open(file); // উইন্ডোজের ডিফল্ট পিডিএফ রিডার/অ্যাপ দিয়ে ওপেন করবে
                    }
                } else {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "File not found at: " + pathOrUrl);
                        alert.show();
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}