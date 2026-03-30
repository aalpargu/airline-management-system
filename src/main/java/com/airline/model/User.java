package com.airline.model;

import java.time.LocalDate;

// Sistemde kayitli kullanici bilgilerini tutar
// Ucus rezervasyonu yapabilir
public class User {

    private String userId;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private LocalDate registrationDate;

   //Yeni Bir kullanıcı oluşturma
    public User(String userId, String username, String password, String fullName,
            String email, LocalDate registrationDate) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.registrationDate = registrationDate;
    }

    //Kayıt tarihi bugüne ayarlanmış yeni bir Kullanıcı oluşturma
    public User(String userId, String username, String password, String fullName, String email) {
        this(userId, username, password, fullName, email, LocalDate.now());
    }

    
    // Getters and Setters

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        User user = (User) obj;
        return userId != null && userId.equals(user.userId);
    }

    @Override
    public int hashCode() {
        return userId != null ? userId.hashCode() : 0;
    }
}
