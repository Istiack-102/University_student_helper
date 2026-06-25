module org.example.university_student_helper {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;

    // ফাঁকা মেইন প্যাকেজের exports/opens লাইনগুলো ডিলিট করে শুধু এগুলো রাখুন:
    exports org.example.university_student_helper.model;
    exports org.example.university_student_helper.utils;
    exports org.example.university_student_helper.gui;
    exports org.example.university_student_helper.DAO;

    opens org.example.university_student_helper.gui to javafx.fxml;
    opens org.example.university_student_helper.model to javafx.fxml;
}