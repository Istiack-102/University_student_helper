package org.example.university_student_helper.gui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.university_student_helper.DAO.ResourceDAO;
import org.example.university_student_helper.model.Resource;

import java.io.File;

public class FreeResourcesScreen {

    private final ResourceDAO resourceDAO = new ResourceDAO();
    private TableView<Resource> tableView;
    private ObservableList<Resource> masterData;

    public VBox createFreeResourcesView(int currentUserId, String currentUserRole) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8fafc;");

        Label titleLabel = new Label("🎯 BUP Global Free Educational Resources");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #1e293b;");

        HBox filterRow = new HBox(15);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> cmbDept = new ComboBox<>();
        cmbDept.setPromptText("Select Dept");
        cmbDept.setEditable(true);
        cmbDept.setPrefWidth(150);

        ComboBox<String> cmbCourse = new ComboBox<>();
        cmbCourse.setPromptText("Select Course");
        cmbCourse.setEditable(true);
        cmbCourse.setPrefWidth(180);
        cmbCourse.setDisable(true);

        ComboBox<String> cmbType = new ComboBox<>();
        cmbType.setPromptText("Select Type");
        cmbType.setEditable(true);
        cmbType.setPrefWidth(150);

        ObservableList<String> allTypes = FXCollections.observableArrayList("ALL", "PDF", "NOTE", "VIDEO_LINK");
        cmbType.setItems(allTypes);
        makeSearchable(cmbType, allTypes);
        cmbType.setValue("ALL");

        Button btnClearFilter = new Button("🔄 Reset Filter");
        btnClearFilter.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        filterRow.getChildren().addAll(
                new Label("Dept:"), cmbDept,
                new Label("Course:"), cmbCourse,
                new Label("Type:"), cmbType,
                btnClearFilter
        );

        tableView = new TableView<>();

        TableColumn<Resource, String> colTitle = new TableColumn<>("Resource Title");
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colTitle.setPrefWidth(220);

        TableColumn<Resource, String> colDept = new TableColumn<>("Dept");
        colDept.setCellValueFactory(new PropertyValueFactory<>("deptCode"));

        TableColumn<Resource, String> colCourse = new TableColumn<>("Course");
        colCourse.setCellValueFactory(new PropertyValueFactory<>("courseCode"));

        TableColumn<Resource, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("resourceType"));

        TableColumn<Resource, String> colRole = new TableColumn<>("Uploaded By");
        colRole.setCellValueFactory(new PropertyValueFactory<>("uploaderRole"));
        colRole.setPrefWidth(120);

        TableColumn<Resource, Double> colRating = new TableColumn<>("⭐️ Avg Rating");
        colRating.setCellValueFactory(new PropertyValueFactory<>("averageRating"));

        tableView.getColumns().addAll(colTitle, colDept, colCourse, colType, colRole, colRating);

        masterData = FXCollections.observableArrayList(resourceDAO.getAllGlobalResources());
        tableView.setItems(masterData);

        ObservableList<String> allDepts = FXCollections.observableArrayList(resourceDAO.getAllDepartments());
        cmbDept.setItems(allDepts);
        makeSearchable(cmbDept, allDepts);

        cmbDept.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && allDepts.contains(newValue)) {
                ObservableList<String> associatedCourses = FXCollections.observableArrayList(resourceDAO.getCoursesByDepartment(newValue));
                cmbCourse.setItems(associatedCourses);
                cmbCourse.setDisable(false);
                makeSearchable(cmbCourse, associatedCourses);

                filterTableData(newValue, null, cmbType.getValue());
            }
        });

        cmbCourse.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            String selectedDept = cmbDept.getValue();
            if (selectedDept != null && newValue != null && cmbCourse.getItems().contains(newValue)) {
                filterTableData(selectedDept, newValue, cmbType.getValue());
            }
        });

        cmbType.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                filterTableData(cmbDept.getValue(), cmbCourse.getValue(), newValue);
            }
        });

        btnClearFilter.setOnAction(e -> {
            cmbDept.setValue(null);
            cmbCourse.setValue(null);
            cmbCourse.getItems().clear();
            cmbCourse.setDisable(true);
            cmbType.setValue("ALL");
            masterData.setAll(resourceDAO.getAllGlobalResources());
            tableView.setItems(masterData);
        });

        tableView.setRowFactory(tv -> {
            TableRow<Resource> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Resource rowData = row.getItem();
                    openResourceLink(rowData.getFileOrLinkUrl()); // 🚀 ফিক্সড মেথড কল
                }
            });
            return row;
        });

        HBox ratingBox = new HBox(15);
        ratingBox.setAlignment(Pos.CENTER_LEFT);
        ratingBox.setPadding(new Insets(10, 0, 0, 0));

        Label rateLabel = new Label("Give Rating to selected resource:");
        rateLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        ComboBox<Integer> cmbStars = new ComboBox<>();
        cmbStars.getItems().addAll(1, 2, 3, 4, 5);
        cmbStars.setValue(5);

        Button btnSubmitRating = new Button("Submit Star Rating");
        btnSubmitRating.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");

        btnSubmitRating.setOnAction(e -> {
            Resource selectedResource = tableView.getSelectionModel().getSelectedItem();
            if (selectedResource == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Please select a resource from the table first!");
                alert.show();
                return;
            }

            boolean success = resourceDAO.submitOrUpdateRating(
                    selectedResource.getId(), currentUserId, currentUserRole, cmbStars.getValue()
            );

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Thank you! Your rating has been recorded.");
                alert.show();
                masterData.setAll(resourceDAO.getAllGlobalResources());
                filterTableData(cmbDept.getValue(), cmbCourse.getValue(), cmbType.getValue());
            }
        });

        ratingBox.getChildren().addAll(rateLabel, cmbStars, btnSubmitRating);

        Label helpLabel = new Label("💡 Tip: Double-click any row to view or open the resource link directly.");
        helpLabel.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic;");

        root.getChildren().addAll(titleLabel, filterRow, tableView, helpLabel, ratingBox);
        return root;
    }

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

    private void filterTableData(String deptCode, String courseCode, String resourceType) {
        ObservableList<Resource> filteredList = FXCollections.observableArrayList();

        for (Resource res : masterData) {
            boolean matchDept = (deptCode == null || res.getDeptCode().equalsIgnoreCase(deptCode));

            boolean matchCourse = (courseCode == null || res.getCourseCode().equalsIgnoreCase(courseCode));

            boolean matchType = (resourceType == null || resourceType.equalsIgnoreCase("ALL") || res.getResourceType().equalsIgnoreCase(resourceType));

            if (matchDept && matchCourse && matchType) {
                filteredList.add(res);
            }
        }
        tableView.setItems(filteredList);
    }

    private void openResourceLink(String pathOrUrl) {
        if (pathOrUrl == null || pathOrUrl.trim().isEmpty()) {
            return;
        }

        try {
            if (pathOrUrl.toLowerCase().startsWith("http://") || pathOrUrl.toLowerCase().startsWith("https://")) {
                if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE)) {
                    java.awt.Desktop.getDesktop().browse(new java.net.URI(pathOrUrl));
                }
            }
            else {
                File file = new File(pathOrUrl);
                if (file.exists()) {
                    if (java.awt.Desktop.isDesktopSupported() && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                        java.awt.Desktop.getDesktop().open(file);
                    }
                } else {
                    Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Resource file not found at local path:\n" + pathOrUrl);
                        alert.show();
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Could not open resource link/file: " + e.getMessage());
        }
    }
}