package org.example.university_student_helper.model;

import java.time.LocalDateTime;

public class user {
    private int id;
    private String fullName;
    private String username;
    private String university;
    private String studentId;
    private String cardPicUrl;
    private String formalPicUrl;
    private String email;
    private String passwordHash;
    private LocalDateTime createdAt;

    public user() {}

    public user(int id, String fullName, String username, String university, String studentId,
                String cardPicUrl, String formalPicUrl, String email, String passwordHash, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.university = university;
        this.studentId = studentId;
        this.cardPicUrl = cardPicUrl;
        this.formalPicUrl = formalPicUrl;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = createdAt;
    }

    public user(String fullName, String username, String university, String studentId,
                String cardPicUrl, String formalPicUrl, String email, String passwordHash) {
        this.fullName = fullName;
        this.username = username;
        this.university = university;
        this.studentId = studentId;
        this.cardPicUrl = cardPicUrl;
        this.formalPicUrl = formalPicUrl;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCardPicUrl() {
        return cardPicUrl;
    }

    public void setCardPicUrl(String cardPicUrl) {
        this.cardPicUrl = cardPicUrl;
    }

    public String getFormalPicUrl() {
        return formalPicUrl;
    }

    public void setFormalPicUrl(String formalPicUrl) {
        this.formalPicUrl = formalPicUrl;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}