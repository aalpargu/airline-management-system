package com.airline.model;

import com.airline.model.enums.StaffRole;

import java.time.LocalDate;

// Havayolu personel bilgilerini tutar
// Rol ve calisma durumu bilgisi icerir
public class Staff {

    private String staffId;
    private String name;
    private String surname;
    private String email;
    private String phone;
    private String password;
    private StaffRole role;
    private LocalDate hireDate;
    private boolean isActive;

    
    public Staff(String staffId, String name, String surname, String email,
            String phone, String password, StaffRole role, LocalDate hireDate, boolean isActive) {
        this.staffId = staffId;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.hireDate = hireDate;
        this.isActive = isActive;
    }

   
    public Staff(String staffId, String name, String surname, String email,
            String phone, String password, StaffRole role) {
        this(staffId, name, surname, email, phone, password, role, LocalDate.now(), true);
    }

    // Getters and Setters

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public String getFullName() {
        return name + " " + surname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public StaffRole getRole() {
        return role;
    }

    public void setRole(StaffRole role) {
        this.role = role;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getStatusDisplay() {
        return isActive ? "Active" : "Inactive";
    }

    @Override
    public String toString() {
        return "Staff{" +
                "staffId='" + staffId + '\'' +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Staff staff = (Staff) obj;
        return staffId != null && staffId.equals(staff.staffId);
    }

    @Override
    public int hashCode() {
        return staffId != null ? staffId.hashCode() : 0;
    }
}
