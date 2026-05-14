package com.organdonor.business.dto;

import java.time.LocalDate;

public class DonorDto {

    private Integer id;
    private String  firstName;
    private String  lastName;
    private LocalDate birthDate;
    private String  gender;
    private String  bloodType;
    private String  phone;
    private String  email;
    private String  address;
    private Integer institutionId;
    private String  institutionName;
    private String  status;
    private String  notes;

    
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final DonorDto dto = new DonorDto();

        public Builder id(Integer id)                   { dto.id = id; return this; }
        public Builder firstName(String v)              { dto.firstName = v; return this; }
        public Builder lastName(String v)               { dto.lastName = v; return this; }
        public Builder birthDate(LocalDate v)           { dto.birthDate = v; return this; }
        public Builder gender(String v)                 { dto.gender = v; return this; }
        public Builder bloodType(String v)              { dto.bloodType = v; return this; }
        public Builder phone(String v)                  { dto.phone = v; return this; }
        public Builder email(String v)                  { dto.email = v; return this; }
        public Builder address(String v)                { dto.address = v; return this; }
        public Builder institutionId(Integer v)         { dto.institutionId = v; return this; }
        public Builder institutionName(String v)        { dto.institutionName = v; return this; }
        public Builder status(String v)                 { dto.status = v; return this; }
        public Builder notes(String v)                  { dto.notes = v; return this; }
        public DonorDto build()                         { return dto; }
    }

    
    public Integer   getId()              { return id; }
    public String    getFirstName()       { return firstName; }
    public String    getLastName()        { return lastName; }
    public String    getFullName()        { return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : ""); }
    public LocalDate getBirthDate()       { return birthDate; }
    public String    getGender()          { return gender; }
    public String    getBloodType()       { return bloodType; }
    public String    getPhone()           { return phone; }
    public String    getEmail()           { return email; }
    public String    getAddress()         { return address; }
    public Integer   getInstitutionId()   { return institutionId; }
    public String    getInstitutionName() { return institutionName; }
    public String    getStatus()          { return status; }
    public String    getNotes()           { return notes; }

    
    public void setId(Integer id)                   { this.id = id; }
    public void setFirstName(String firstName)       { this.firstName = firstName; }
    public void setLastName(String lastName)         { this.lastName = lastName; }
    public void setBirthDate(LocalDate birthDate)    { this.birthDate = birthDate; }
    public void setGender(String gender)             { this.gender = gender; }
    public void setBloodType(String bloodType)       { this.bloodType = bloodType; }
    public void setPhone(String phone)               { this.phone = phone; }
    public void setEmail(String email)               { this.email = email; }
    public void setAddress(String address)           { this.address = address; }
    public void setInstitutionId(Integer v)          { this.institutionId = v; }
    public void setInstitutionName(String v)         { this.institutionName = v; }
    public void setStatus(String status)             { this.status = status; }
    public void setNotes(String notes)               { this.notes = notes; }
}
