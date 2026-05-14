package com.organdonor.data.mapper;

import com.organdonor.data.entity.Donor;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Gender;
import com.organdonor.data.entity.Donor.Status;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class DonorMapper {

    
    public Donor mapRow(ResultSet rs) throws SQLException {
        Donor donor = new Donor();

        donor.setId(rs.getInt("id"));
        donor.setFirstName(rs.getString("first_name"));
        donor.setLastName(rs.getString("last_name"));

        String birthDateStr = rs.getString("birth_date");
        if (birthDateStr != null && !birthDateStr.isBlank()) {
            donor.setBirthDate(LocalDate.parse(birthDateStr));
        }

        String genderStr = rs.getString("gender");
        if (genderStr != null) {
            donor.setGender(Gender.valueOf(genderStr.toUpperCase()));
        }

        String bloodTypeStr = rs.getString("blood_type");
        if (bloodTypeStr != null) {
            donor.setBloodType(BloodType.fromString(bloodTypeStr));
        }

        donor.setPhone(rs.getString("phone"));
        donor.setEmail(rs.getString("email"));
        donor.setAddress(rs.getString("address"));

        int instId = rs.getInt("institution_id");
        if (!rs.wasNull()) {
            donor.setInstitutionId(instId);
        }

        
        try {
            donor.setInstitutionName(rs.getString("institution_name"));
        } catch (SQLException ignored) {}

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            donor.setStatus(Status.valueOf(statusStr.toUpperCase()));
        }

        String regDate = rs.getString("registration_date");
        if (regDate != null && !regDate.isBlank()) {
            try {
                donor.setRegistrationDate(LocalDateTime.parse(regDate.replace(" ", "T")));
            } catch (Exception ignored) {}
        }

        donor.setNotes(rs.getString("notes"));
        return donor;
    }
}
