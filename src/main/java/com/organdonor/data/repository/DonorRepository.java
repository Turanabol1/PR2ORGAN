package com.organdonor.data.repository;

import com.organdonor.data.entity.Donor;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Status;

import java.util.List;

public interface DonorRepository extends Repository<Donor, Integer> {

    
    List<Donor> findByLastName(String lastName);

    
    List<Donor> findByBloodType(BloodType bloodType);

    
    List<Donor> findByStatus(Status status);

    
    List<Donor> search(String query);

    
    int countByStatus(Status status);
}
