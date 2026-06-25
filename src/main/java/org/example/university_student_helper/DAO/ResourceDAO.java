package org.example.university_student_helper.DAO;

import org.example.university_student_helper.model.Resource;
import org.example.university_student_helper.utils.database_connection; // 🔌 ডাটাবেজ কানেকশন ইউটিল

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResourceDAO {

    // 👤 ইউজারের নিজস্ব আপলোড করা সব কনটেন্ট তুলে আনা (Average Rating সহ)
    public List<Resource> getMyContent(int uploaderId, String uploaderRole) {
        List<Resource> list = new ArrayList<>();

        String query = "SELECT r.id, r.title, r.description, r.resource_type, r.file_or_link_url, r.created_at, " +
                "r.uploader_id, r.uploader_role, " +
                "d.dept_code, c.course_code, IFNULL(AVG(ra.rating_value), 0.0) AS avg_rating " +
                "FROM resources r " +
                "JOIN departments d ON r.dept_id = d.id " +
                "JOIN courses c ON r.course_id = c.id " +
                "LEFT JOIN ratings ra ON r.id = ra.resource_id " +
                "WHERE r.uploader_id = ? AND r.uploader_role = ? " +
                "GROUP BY r.id, d.dept_code, c.course_code, r.uploader_id, r.uploader_role " +
                "ORDER BY r.created_at DESC";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, uploaderId);
            ps.setString(2, uploaderRole);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Resource(
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getString("resource_type"),
                            rs.getString("file_or_link_url"),
                            rs.getString("dept_code"),
                            rs.getString("course_code"),
                            rs.getDouble("avg_rating"),
                            rs.getTimestamp("created_at"),
                            rs.getInt("uploader_id"),
                            rs.getString("uploader_role")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 📥 নতুন রিসোর্স ডাটাবেজে আপলোড/সেভ করা
    public boolean uploadResource(int deptId, int courseId, int uploaderId, String uploaderRole,
                                  String title, String desc, String type, String url) {
        String query = "INSERT INTO resources (dept_id, course_id, uploader_id, uploader_role, title, description, resource_type, file_or_link_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, deptId);
            ps.setInt(2, courseId);
            ps.setInt(3, uploaderId);
            ps.setString(4, uploaderRole);
            ps.setString(5, title);
            ps.setString(6, desc);
            ps.setString(7, type);
            ps.setString(8, url);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 🌍 ডাটাবেজ থেকে সবার আপলোড করা গ্লোবাম রিসোর্স তুলে আনা (অ্যাভারেজ রেটিং সহ)
    public List<Resource> getAllGlobalResources() {
        List<Resource> list = new ArrayList<>();

        String query = "SELECT r.id, r.title, r.description, r.resource_type, r.file_or_link_url, r.created_at, " +
                "r.uploader_id, r.uploader_role, " +
                "d.dept_code, c.course_code, IFNULL(AVG(ra.rating_value), 0.0) AS avg_rating " +
                "FROM resources r " +
                "JOIN departments d ON r.dept_id = d.id " +
                "JOIN courses c ON r.course_id = c.id " +
                "LEFT JOIN ratings ra ON r.id = ra.resource_id " +
                "GROUP BY r.id, d.dept_code, c.course_code, r.uploader_id, r.uploader_role " +
                "ORDER BY r.created_at DESC";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Resource(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("resource_type"),
                        rs.getString("file_or_link_url"),
                        rs.getString("dept_code"),
                        rs.getString("course_code"),
                        rs.getDouble("avg_rating"),
                        rs.getTimestamp("created_at"),
                        rs.getInt("uploader_id"),
                        rs.getString("uploader_role")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ⭐️ কোনো রিসোর্সে ১-৫ স্টার রেটিং সাবমিট বা আপডেট করা (UPSERT লজিক)
    public boolean submitOrUpdateRating(int resourceId, int raterId, String raterRole, int ratingValue) {
        String query = "INSERT INTO ratings (resource_id, rater_id, rater_role, rating_value) VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE rating_value = ?";

        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, resourceId);
            ps.setInt(2, raterId);
            ps.setString(3, raterRole);
            ps.setInt(4, ratingValue);
            ps.setInt(5, ratingValue);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 🏛️ ডাটাবেজ থেকে সব ডিপার্টমেন্ট কোড নিয়ে আসার মেথড
    public List<String> getAllDepartments() {
        List<String> depts = new ArrayList<>();
        String query = "SELECT dept_code FROM departments ORDER BY dept_code ASC";
        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                depts.add(rs.getString("dept_code"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return depts;
    }

    // 📚 নির্দিষ্ট ডিপার্টমেন্ট অনুযায়ী সব কোর্স কোড নিয়ে আসার মেথড
    public List<String> getCoursesByDepartment(String deptCode) {
        List<String> courses = new ArrayList<>();
        String query = "SELECT c.course_code FROM courses c " +
                "JOIN departments d ON c.dept_id = d.id " +
                "WHERE d.dept_code = ? ORDER BY c.course_code ASC";
        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, deptCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(rs.getString("course_code"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    // 🎯 [নতুন সংযোজন] ডিপার্টমেন্ট কোড/নাম দিয়ে ডেটাবেজ থেকে আসল ID খোঁজার মেথড
    public int getDepartmentIdByName(String deptCode) {
        String query = "SELECT id FROM departments WHERE dept_code = ?";
        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, deptCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // খুঁজে না পাওয়া গেলে -1 রিটার্ন করবে
    }

    // 🎯 [নতুন সংযোজন] কোর্স কোড দিয়ে ডেটাবেজ থেকে আসল ID খোঁজার মেথড
    public int getCourseIdByName(String courseCode) {
        String query = "SELECT id FROM courses WHERE course_code = ?";
        try (Connection conn = database_connection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, courseCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // খুঁজে না পাওয়া গেলে -1 রিটার্ন করবে
    }
}