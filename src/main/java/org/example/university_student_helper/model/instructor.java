package org.example.university_student_helper.model;

import java.time.LocalDateTime;

public class instructor {
    // 🛠️ ১. নতুন আইডি ভেরিয়েবল যুক্ত করা হলো
    private int id;
    private String fullName;
    private String username;
    private String university;
    private String idOrNid;
    private boolean isUndergraduate;
    private String preferredSubject;
    private String githubUrl;
    private String email;
    private String passwordHash;
    private String formalPicUrl;
    private String idCardPicUrl;
    private LocalDateTime createdAt;

    public instructor() {}

    // 🛠️ ২. ডাটাবেজ থেকে আইডি সহ ডেটা তুলে অবজেক্ট বানানোর জন্য অল-আর্গুমেন্ট কনস্ট্রাক্টর
    public instructor(int id, String fullName, String username, String university, String idOrNid,
                      boolean isUndergraduate, String preferredSubject, String githubUrl,
                      String email, String passwordHash, String formalPicUrl, String idCardPicUrl, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.university = university;
        this.idOrNid = idOrNid;
        this.isUndergraduate = isUndergraduate;
        this.preferredSubject = preferredSubject;
        this.githubUrl = githubUrl;
        this.email = email;
        this.passwordHash = passwordHash;
        this.formalPicUrl = formalPicUrl;
        this.idCardPicUrl = idCardPicUrl;
        this.createdAt = createdAt;
    }

    // নতুন ইন্সট্রাক্টর রেজিস্ট্রেশনের জন্য কনস্ট্রাক্টর (আইডি ছাড়া)
    public instructor(String fullName, String username, String university, String idOrNid,
                      boolean isUndergraduate, String preferredSubject, String githubUrl,
                      String email, String passwordHash, String formalPicUrl, String idCardPicUrl) {
        this.fullName = fullName;
        this.username = username;
        this.university = university;
        this.idOrNid = idOrNid;
        this.isUndergraduate = isUndergraduate;
        this.preferredSubject = preferredSubject;
        this.githubUrl = githubUrl;
        this.email = email;
        this.passwordHash = passwordHash;
        this.formalPicUrl = formalPicUrl;
        this.idCardPicUrl = idCardPicUrl;
        this.createdAt = LocalDateTime.now();
    }

    // 🛠️ ৩. আইডি এর জন্য Getter এবং Setter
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

    public String getIdOrNid() {
        return idOrNid;
    }

    public void setIdOrNid(String idOrNid) {
        this.idOrNid = idOrNid;
    }

    public boolean isUndergraduate() {
        return isUndergraduate;
    }

    public void setUndergraduate(boolean undergraduate) {
        isUndergraduate = undergraduate;
    }

    public String getPreferredSubject() {
        return preferredSubject;
    }

    public void setPreferredSubject(String preferredSubject) {
        this.preferredSubject = preferredSubject;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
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

    public String getFormalPicUrl() {
        return formalPicUrl;
    }

    public void setFormalPicUrl(String formalPicUrl) {
        this.formalPicUrl = formalPicUrl;
    }

    public String getIdCardPicUrl() {
        return idCardPicUrl;
    }

    public void setIdCardPicUrl(String idCardPicUrl) {
        this.idCardPicUrl = idCardPicUrl;
    }
}