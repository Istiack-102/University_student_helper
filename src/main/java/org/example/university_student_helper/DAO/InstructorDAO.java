package org.example.university_student_helper.DAO;

import org.example.university_student_helper.model.instructor;
import org.example.university_student_helper.utils.database_connection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class InstructorDAO {

    // =========================================================================
    // 📥 ১. ডাটাবেজে ইনস্ট্রাক্টর তথ্য সেভ করার মেথড (Sign Up এর জন্য)
    // =========================================================================
    public boolean saveInstructor(instructor inst) {
        // SQL কোয়েরিতে formal_pic_url এবং id_card_pic_url যোগ করা হয়েছে (মোট ১২টি কলাম)
        String sql = "INSERT INTO instructor (full_name, username, university, id_or_nid, " +
                "is_undergraduate, preferred_subject, github_url, email, password_hash, " +
                "formal_pic_url, id_card_pic_url, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, inst.getFullName());
            stmt.setString(2, inst.getUsername());
            stmt.setString(3, inst.getUniversity());
            stmt.setString(4, inst.getIdOrNid());
            stmt.setBoolean(5, inst.isUndergraduate());
            stmt.setString(6, inst.getPreferredSubject());
            stmt.setString(7, inst.getGithubUrl());
            stmt.setString(8, inst.getEmail());
            stmt.setString(9, inst.getPasswordHash());

            // 📸 নতুন ইমেজ পাথ দুটির গেটার এখানে সেট করা হলো
            stmt.setString(10, inst.getFormalPicUrl());
            stmt.setString(11, inst.getIdCardPicUrl());

            // টাইমস্ট্যাম্প এখন ১২ নম্বর ইন্ডেক্সে চলে গেছে
            stmt.setTimestamp(12, Timestamp.valueOf(inst.getCreatedAt()));

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            System.out.println("❌ ডাটাবেজে ইনস্ট্রাক্টর সেভ করতে সমস্যা হয়েছে!");
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // 📤 ২. ইউজারনেম দিয়ে ইনস্ট্রাক্টর তথ্য গেট করার মেথড (Login/Fetch এর জন্য)
    // =========================================================================
    public instructor getInstructorByUsername(String username) {
        String sql = "SELECT * FROM instructor WHERE username = ?";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // ডাটাবেজ থেকে নতুন দুটি কলাম (formal_pic_url, id_card_pic_url) সহ অবজেক্ট তৈরি
                    instructor inst = new instructor(
                            rs.getString("full_name"),
                            rs.getString("username"),
                            rs.getString("university"),
                            rs.getString("id_or_nid"),
                            rs.getBoolean("is_undergraduate"),
                            rs.getString("preferred_subject"),
                            rs.getString("github_url"),
                            rs.getString("email"),
                            rs.getString("password_hash"),
                            rs.getString("formal_pic_url"),  // নতুন ফিল্ড ১
                            rs.getString("id_card_pic_url")  // নতুন ফিল্ড ২
                    );
                    inst.setId(rs.getInt("id"));
                    inst.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());

                    return inst;
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ ডাটাবেজ থেকে ইনস্ট্রাক্টর ডাটা ফেচ করতে সমস্যা হয়েছে!");
            e.printStackTrace();
        }
        return null; // 🛠️ টাইপো ফিক্সড: 'null c' থেকে পরিবর্তন করে 'null' করা হয়েছে
    }
}