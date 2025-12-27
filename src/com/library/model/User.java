package com.library.model;

import java.time.LocalDate;

public class User {
    private int userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private UserType userType;
    private LocalDate createdAt;
    private LocalDate updatedAt;

    public enum UserType {
        ADMIN, LIBRARIAN, MEMBER
    }

    public User() {}

    public User(String username, String password, String fullName, String email, UserType userType) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.userType = userType;
    }

    public User(int userId, String username, String fullName, String email, UserType userType) {
        this.userId = userId;
        this.username = username;
        this.fullName = fullName;
        this.email = email;
        this.userType = userType;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public UserType getUserType() { return userType; }
    public void setUserType(UserType userType) { this.userType = userType; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public LocalDate getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDate updatedAt) { this.updatedAt = updatedAt; }

    public boolean isAdmin() { return userType == UserType.ADMIN; }
    public boolean isLibrarian() { return userType == UserType.LIBRARIAN; }
    public boolean isMember() { return userType == UserType.MEMBER; }

    @Override
    public String toString() {
        return String.format("User[ID: %d, Username: %s, Name: %s, Email: %s, Type: %s]",
                userId, username, fullName, email, userType);
    }
}
