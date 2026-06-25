package org.example.university_student_helper.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class database_connection {

    private static final String URL = "jdbc:mysql://localhost:3306/university";
    private static final String USER = "root"; // 🛠️ এখানে 'root@' থেকে '@' রিমুভ করা হয়েছে
    private static final String PASSWORD = "istiack123@";

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connection Successful!");
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}