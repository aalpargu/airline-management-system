package com.airline.service;

import com.airline.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Kullanici hesaplarini yoneten sinif(Kayit, giris vs islemleri)

public class UserManager {

    private List<User> userList;
    private int nextIdCounter;

    public UserManager() {
        this.userList = new ArrayList<>();
        this.nextIdCounter = 1;
    }

    
    public String generateUserId() {
        int maxId = 0;
        for (User user : userList) {
            String id = user.getUserId();
            if (id != null && id.startsWith("U")) {
                try {
                    int num = Integer.parseInt(id.substring(1));
                    if (num > maxId) {
                        maxId = num;
                    }
                } catch (NumberFormatException e) {
                    
                }
            }
        }
        nextIdCounter = maxId + 1;
        return String.format("U%03d", nextIdCounter);
    }

    
    public boolean registerUser(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            return false;
        }
  
        if (isUsernameTaken(user.getUsername())) {
            return false;
        }
        userList.add(user);
        return true;
    }

    
    public Optional<User> authenticate(String username, String password) {
        return userList.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username)
                        && u.getPassword().equals(password))
                .findFirst();
    }

    
    public boolean isUsernameTaken(String username) {
        return userList.stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }

   
    public Optional<User> getUserById(String userId) {
        return userList.stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst();
    }

    
    public Optional<User> getUserByUsername(String username) {
        return userList.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    
    public List<User> getAllUsers() {
        return new ArrayList<>(userList);
    }

    
    public int getUserCount() {
        return userList.size();
    }

    
    public boolean updateUser(User user) {
        if (user == null || user.getUserId() == null) {
            return false;
        }
        for (int i = 0; i < userList.size(); i++) {
            if (userList.get(i).getUserId().equals(user.getUserId())) {
                userList.set(i, user);
                return true;
            }
        }
        return false;
    }

    
    public boolean deleteUser(String userId) {
        return userList.removeIf(u -> u.getUserId().equals(userId));
    }

    
    public void clearAll() {
        userList.clear();
        nextIdCounter = 1;
    }

    public void setUserList(List<User> users) {
        this.userList = new ArrayList<>(users);
    }
}
