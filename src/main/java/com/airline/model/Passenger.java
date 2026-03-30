package com.airline.model;

import java.io.Serializable;

// Yolcu bilgilerini tutar (isim, iletisim vs.)
public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    private String passengerId;
    private String name;
    private String surname;
    private String contactInfo;

    public Passenger() {
    }

    public Passenger(String passengerId, String name, String surname, String contactInfo) {
        this.passengerId = passengerId;
        this.name = name;
        this.surname = surname;
        this.contactInfo = contactInfo;
    }

   
    public String getFullName() {
        return name + " " + surname;
    }

    // Getters and Setters
    public String getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(String passengerId) {
        this.passengerId = passengerId;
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

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    @Override
    public String toString() {
        return "Passenger{" +
                "passengerId='" + passengerId + '\'' +
                ", name='" + name + '\'' +
                ", surname='" + surname + '\'' +
                ", contactInfo='" + contactInfo + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Passenger passenger = (Passenger) o;
        return passengerId != null && passengerId.equals(passenger.passengerId);
    }

    @Override
    public int hashCode() {
        return passengerId != null ? passengerId.hashCode() : 0;
    }
}
