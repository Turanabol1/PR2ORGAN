package com.organdonor.data.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Donor extends BaseEntity {

    
    public enum Gender { MALE, FEMALE }

    
    public enum Status { ACTIVE, DECEASED, INACTIVE }

    
    public enum BloodType {
        A_PLUS("A+"), A_MINUS("A-"), B_PLUS("B+"), B_MINUS("B-"),
        AB_PLUS("AB+"), AB_MINUS("AB-"), O_PLUS("O+"), O_MINUS("O-");

        private final String display;
        BloodType(String display) { this.display = display; }
        public String getDisplay() { return display; }

        public static BloodType fromString(String s) {
            for (BloodType bt : values()) {
                if (bt.display.equalsIgnoreCase(s)) return bt;
            }
            throw new IllegalArgumentException("Unknown blood type: " + s);
        }
    }

    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private Gender gender;
    private BloodType bloodType;
    private String phone;
    private String email;
    private String address;
    private Integer institutionId;
    private String institutionName; 
    private Status status;
    private LocalDateTime registrationDate;
    private String notes;

    public Donor() {}

    

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }

    public BloodType getBloodType() { return bloodType; }
    public void setBloodType(BloodType bloodType) { this.bloodType = bloodType; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getInstitutionId() { return institutionId; }
    public void setInstitutionId(Integer institutionId) { this.institutionId = institutionId; }

    public String getInstitutionName() { return institutionName; }
    public void setInstitutionName(String institutionName) { this.institutionName = institutionName; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Override
    public String toString() {
        return "Donor{id=" + getId() + ", fullName='" + getFullName() + "', bloodType=" + bloodType + "}";
    }
}
