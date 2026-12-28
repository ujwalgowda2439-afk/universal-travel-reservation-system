package com.utrs.model;

import java.sql.Date;

public class Passenger {
    private int passengerId;
    private String fullName;
    private String email;
    private String phone;
    private String gender;
    private Date dateOfBirth;
    private String idProofType;
    private String idProofNumber;
    private String address;

    public Passenger() {}

    public Passenger(String fullName, String email, String phone, String gender,
                     Date dateOfBirth, String idProofType, String idProofNumber, String address) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber;
        this.address = address;
    }

    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getIdProofType() { return idProofType; }
    public void setIdProofType(String idProofType) { this.idProofType = idProofType; }

    public String getIdProofNumber() { return idProofNumber; }
    public void setIdProofNumber(String idProofNumber) { this.idProofNumber = idProofNumber; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return String.format("[%d] %-20s | %-25s | %-12s | %s (%s)",
                passengerId, fullName, email, phone, idProofType, idProofNumber);
    }
}
