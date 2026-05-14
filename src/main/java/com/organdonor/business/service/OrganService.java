package com.organdonor.business.service;

import com.organdonor.data.entity.DonorOrgan;
import com.organdonor.data.entity.DonorOrgan.Status;
import com.organdonor.data.entity.OrganType;
import com.organdonor.data.repository.DonorOrganRepository;
import com.organdonor.data.repository.OrganTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class OrganService {

    private static final Logger log = LoggerFactory.getLogger(OrganService.class);

    private final DonorOrganRepository donorOrganRepository;
    private final OrganTypeRepository  organTypeRepository;

    public OrganService(DonorOrganRepository donorOrganRepository,
                        OrganTypeRepository  organTypeRepository) {
        this.donorOrganRepository = donorOrganRepository;
        this.organTypeRepository  = organTypeRepository;
    }

    
    public List<DonorOrgan> findAll() {
        return donorOrganRepository.findAll();
    }

    
    public List<DonorOrgan> findByDonorId(Integer donorId) {
        return donorOrganRepository.findByDonorId(donorId);
    }

    
    public List<DonorOrgan> findByStatus(Status status) {
        return donorOrganRepository.findByStatus(status);
    }

    
    public List<OrganType> findAllOrganTypes() {
        return organTypeRepository.findAll();
    }

    
    public DonorOrgan save(DonorOrgan organDonation) {
        if (organDonation.getDonorId() == null) {
            throw new IllegalArgumentException("Не вказаний донор");
        }
        if (organDonation.getOrganTypeId() == null) {
            throw new IllegalArgumentException("Не вказаний тип органу");
        }
        if (organDonation.getStatus() == null) {
            organDonation.setStatus(Status.AVAILABLE);
        }
        return donorOrganRepository.save(organDonation);
    }

    
    public void updateStatus(Integer id, Status status) {
        DonorOrgan organ = donorOrganRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Орган не знайдений id=" + id));
        organ.setStatus(status);
        donorOrganRepository.save(organ);
        log.info("DonorOrgan id={} status changed to {}", id, status);
    }

    
    public boolean delete(Integer id) {
        if (!donorOrganRepository.existsById(id)) {
            throw new IllegalArgumentException("Запис не знайдений id=" + id);
        }
        return donorOrganRepository.deleteById(id);
    }

    
    public List<String[]> getOrganStatistics() {
        return donorOrganRepository.getOrganStatistics();
    }

    
    public List<String[]> getDonorsByBloodTypeStats() {
        return donorOrganRepository.getDonorsByBloodTypeStats();
    }
}
