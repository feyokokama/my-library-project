package com.example.project_backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "user")
public class User {
    @Id
    private String id; // email as id
    private String name;
    private boolean isAdmin;
    private LocalDate joinedAt;

    private boolean dashboardVisible = false; // default hidden
    private boolean booksVisible = false;
    private boolean profileVisible = false;
    private String nickname; // new nickname field

    public User() {
    }

    public User(String id, String name) {
        this.id = id;
        this.name = name;
        this.nickname = id; // default nickname
        this.joinedAt = LocalDate.now();
        this.isAdmin = false;
        this.dashboardVisible = true;
        this.booksVisible = true;
        this.profileVisible = true;
    }

    public boolean isProfileVisible() {
        return profileVisible;
    }

    public void setProfileVisible(boolean profileVisible) {
        this.profileVisible = profileVisible;
    }

    public boolean isBooksVisible() {
        return booksVisible;
    }

    public void setBooksVisible(boolean booksVisible) {
        this.booksVisible = booksVisible;
    }

    public LocalDate getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDate joinedAt) {
        this.joinedAt = joinedAt;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isDashboardVisible() {
        return dashboardVisible;
    }

    public void setDashboardVisible(boolean dashboardVisible) {
        this.dashboardVisible = dashboardVisible;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        if (nickname == null || nickname.length() < 1 || nickname.length() > 30) {
            throw new IllegalArgumentException("Nickname must be between 1 and 30 characters");
        }
        // Permitir apenas letras, números, underscore e hífen
        if (!nickname.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Nickname can only contain letters, numbers, underscores, and hyphens");
        }
        this.nickname = nickname;
    }

}