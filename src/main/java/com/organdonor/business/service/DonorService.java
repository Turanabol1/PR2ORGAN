package com.organdonor.business.service;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Status;

import java.util.List;
import java.util.Optional;

public interface DonorService {

    
    List<DonorDto> findAll();

    
    Optional<DonorDto> findById(Integer id);

    
    List<DonorDto> search(String query);

    
    List<DonorDto> findByBloodType(String bloodType);

    
    List<DonorDto> findByStatus(String status);

    
    DonorDto save(DonorDto donorDto);

    
    boolean delete(Integer id);

    
    DonorStatistics getStatistics();

    
    record DonorStatistics(int totalActive, int totalDeceased, int totalInactive, int totalOrgans) {}
}
