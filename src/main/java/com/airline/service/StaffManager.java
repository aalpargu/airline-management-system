package com.airline.service;

import com.airline.model.Staff;
import com.airline.model.enums.StaffRole;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Personel yonetimi (ekleme, silme, guncelleme vs.)
public class StaffManager {

    private List<Staff> staffList;
    private int nextIdCounter;

    public StaffManager() {
        this.staffList = new ArrayList<>();
        this.nextIdCounter = 1;
    }

    //Staf Id Uretme
    public String generateStaffId() {
        int maxId = 0;
        for (Staff staff : staffList) {
            String id = staff.getStaffId();
            if (id != null && id.startsWith("S")) {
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
        return String.format("S%03d", nextIdCounter);
    }

    
    public Optional<Staff> authenticate(String email, String password) {
        return staffList.stream()
                .filter(s -> s.isActive()
                        && s.getEmail().equalsIgnoreCase(email)
                        && s.getPassword() != null
                        && s.getPassword().equals(password))
                .findFirst();
    }

    //Staff ekleme
    public boolean addStaff(Staff staff) {
        if (staff == null || staff.getStaffId() == null) {
            return false;
        }
        if (getStaffById(staff.getStaffId()).isPresent()) {
            return false;
        }
        staffList.add(staff);
        return true;
    }

   //Staff düzenleme
    public boolean updateStaff(Staff staff) {
        if (staff == null || staff.getStaffId() == null) {
            return false;
        }
        for (int i = 0; i < staffList.size(); i++) {
            if (staffList.get(i).getStaffId().equals(staff.getStaffId())) {
                staffList.set(i, staff);
                return true;
            }
        }
        return false;
    }

    
    public boolean deleteStaff(String staffId) {
        return staffList.removeIf(s -> s.getStaffId().equals(staffId));
    }

   
    public Optional<Staff> getStaffById(String staffId) {
        return staffList.stream()
                .filter(s -> s.getStaffId().equals(staffId))
                .findFirst();
    }

    
    public List<Staff> getAllStaff() {
        return new ArrayList<>(staffList);
    }

  
    public List<Staff> getStaffByRole(StaffRole role) {
        return staffList.stream()
                .filter(s -> s.getRole() == role)
                .collect(Collectors.toList());
    }

    
    public List<Staff> getActiveStaff() {
        return staffList.stream()
                .filter(Staff::isActive)
                .collect(Collectors.toList());
    }

    
    public List<Staff> searchByName(String query) {
        String lowerQuery = query.toLowerCase();
        return staffList.stream()
                .filter(s -> s.getName().toLowerCase().contains(lowerQuery) ||
                        s.getSurname().toLowerCase().contains(lowerQuery) ||
                        s.getFullName().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    
    public int getStaffCount() {
        return staffList.size();
    }

   
    public int getActiveStaffCount() {
        return (int) staffList.stream().filter(Staff::isActive).count();
    }

   
    public void clearAll() {
        staffList.clear();
        nextIdCounter = 1;
    }

   
    public void setStaffList(List<Staff> staff) {
        this.staffList = new ArrayList<>(staff);
    }
}
