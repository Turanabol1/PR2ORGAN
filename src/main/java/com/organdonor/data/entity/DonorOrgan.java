package com.organdonor.data.entity;

import java.time.LocalDateTime;

public class DonorOrgan extends BaseEntity {

    public enum Status { AVAILABLE, TRANSPLANTED, EXPIRED, REJECTED }

    private Integer donorId;
    private String  donorFullName; 
    private Integer organTypeId;
    private String  organTypeName; 
    private LocalDateTime donationDate;
    private Status  status;
    private String  notes;

    public DonorOrgan() {}

    public Integer getDonorId() { return donorId; }
    public void setDonorId(Integer donorId) { this.donorId = donorId; }

    public String getDonorFullName() { return donorFullName; }
    public void setDonorFullName(String donorFullName) { this.donorFullName = donorFullName; }

    public Integer getOrganTypeId() { return organTypeId; }
    public void setOrganTypeId(Integer organTypeId) { this.organTypeId = organTypeId; }

    public String getOrganTypeName() { return organTypeName; }
    public void setOrganTypeName(String organTypeName) { this.organTypeName = organTypeName; }

    public LocalDateTime getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDateTime donationDate) { this.donationDate = donationDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
