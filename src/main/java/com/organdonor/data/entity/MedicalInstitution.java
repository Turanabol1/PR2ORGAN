package com.organdonor.data.entity;

public class MedicalInstitution extends BaseEntity {

    private String  name;
    private String  city;
    private String  address;
    private String  phone;
    private String  email;
    private boolean active;

    public MedicalInstitution() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() { return name + " (" + city + ")"; }
}
