package org.example.university_student_helper.model;

import java.sql.Timestamp;

public class Resource {
    private int id;
    private String title;
    private String description;
    private String resourceType;
    private String fileOrLinkUrl;
    private String deptCode;
    private String courseCode;
    private double averageRating;
    private Timestamp createdAt;
    private String uploaderRole;
    // 🎯 এরর ফিক্স করার জন্য নতুন ফিল্ড যুক্ত করা হলো
    private int uploaderId;

    // অল-আর্গুমেন্ট কনস্ট্রাক্টর (uploaderId সহ আপডেট করা হলো)
    public Resource(int id, String title, String description, String resourceType,
                    String fileOrLinkUrl, String deptCode, String courseCode,
                    double averageRating, Timestamp createdAt, int uploaderId, String uploaderRole) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.resourceType = resourceType;
        this.fileOrLinkUrl = fileOrLinkUrl;
        this.deptCode = deptCode;
        this.courseCode = courseCode;
        this.averageRating = averageRating;
        this.createdAt = createdAt;
        this.uploaderId = uploaderId;
        this.uploaderRole = uploaderRole;
    }

    // Getters & Setters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getResourceType() { return resourceType; }
    public String getFileOrLinkUrl() { return fileOrLinkUrl; }
    public String getDeptCode() { return deptCode; }
    public String getCourseCode() { return courseCode; }
    public double getAverageRating() { return averageRating; }
    public Timestamp getCreatedAt() { return createdAt; }
    public String getUploaderRole() { return uploaderRole; }

    // 🚀 নতুন Getter মেথড (যা ContributionScreen ব্যবহার করবে)
    public int getUploaderId() { return uploaderId; }

    public void setUploaderRole(String uploaderRole) { this.uploaderRole = uploaderRole; }
    public void setDescription(String description) { this.description = description; }
}