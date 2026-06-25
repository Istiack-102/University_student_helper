package org.example.university_student_helper.DAO;

import org.example.university_student_helper.model.user;
import org.example.university_student_helper.utils.database_connection;

import java.sql.*;

public class UserDAO {

    public boolean saveUser(user user) {
        // টেবিলের কলামের নাম অনুযায়ী SQL আপডেট করা হলো
        String sql = "INSERT INTO user (full_name, username, university, id_or_nid, id_card_pic_url, formal_pic_url, email, password_hash, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getUsername());
            stmt.setString(3, user.getUniversity());
            stmt.setString(4, user.getStudentId()); // ডাটাবেজের id_or_nid এর সাথে মিলবে
            stmt.setString(5, user.getCardPicUrl()); // ডাটাবেজের id_card_pic_url এর সাথে মিলবে
            stmt.setString(6, user.getFormalPicUrl());
            stmt.setString(7, user.getEmail());
            stmt.setString(8, user.getPasswordHash());
            stmt.setTimestamp(9, Timestamp.valueOf(user.getCreatedAt()));

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public user getUserByUsername(String username) {
        String sql = "SELECT * FROM user WHERE username = ?";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // ডাটাবেজের কলামের নাম অনুযায়ী getString এ নামগুলো বসানো হয়েছে
                    user userObj = new user(
                            rs.getString("full_name"),
                            rs.getString("username"),
                            rs.getString("university"),
                            rs.getString("id_or_nid"),      // সঠিক কলাম নাম
                            rs.getString("id_card_pic_url"), // সঠিক কলাম নাম
                            rs.getString("formal_pic_url"),
                            rs.getString("email"),
                            rs.getString("password_hash")
                    );
                    // যদি আপনার user ক্লাসে setId মেথড থাকে, তবে ডাটাবেজের ID টি সেট করে দিন:
                    userObj.setId(rs.getInt("id"));
                    return userObj;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

}