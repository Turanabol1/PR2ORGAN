package com.organdonor.data.entity;

public class OrganType extends BaseEntity {

    private String name;
    private String description;
    private boolean paired;

    public OrganType() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isPaired() { return paired; }
    public void setPaired(boolean paired) { this.paired = paired; }

    @Override
    public String toString() { return name; }
}
