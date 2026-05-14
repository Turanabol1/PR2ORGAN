package com.organdonor.business.service;

import com.organdonor.business.dto.DonorDto;
import com.organdonor.business.validation.DonorValidator;
import com.organdonor.data.entity.Donor;
import com.organdonor.data.entity.Donor.BloodType;
import com.organdonor.data.entity.Donor.Gender;
import com.organdonor.data.entity.Donor.Status;
import com.organdonor.data.repository.DonorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DonorServiceImpl implements DonorService {

    private static final Logger log = LoggerFactory.getLogger(DonorServiceImpl.class);

    private final DonorRepository   donorRepository;
    private final DonorValidator    validator;

    
    public DonorServiceImpl(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
        this.validator       = new DonorValidator();
    }

    @Override
    public List<DonorDto> findAll() {
        return donorRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<DonorDto> findById(Integer id) {
        return donorRepository.findById(id).map(this::toDto);
    }

    @Override
    public List<DonorDto> search(String query) {
        if (query == null || query.isBlank()) return findAll();
        return donorRepository.search(query.trim()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DonorDto> findByBloodType(String bloodType) {
        BloodType bt = BloodType.fromString(bloodType);
        return donorRepository.findByBloodType(bt).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<DonorDto> findByStatus(String status) {
        Status s = Status.valueOf(status.toUpperCase());
        return donorRepository.findByStatus(s).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public DonorDto save(DonorDto dto) {
        
        validator.validate(dto);

        Donor donor = toEntity(dto);
        Donor saved = donorRepository.save(donor);
        log.info("Donor saved: id={}, name={}", saved.getId(), saved.getFullName());
        return toDto(saved);
    }

    @Override
    public boolean delete(Integer id) {
        if (!donorRepository.existsById(id)) {
            throw new IllegalArgumentException("Донор з id=" + id + " не знайдений");
        }
        return donorRepository.deleteById(id);
    }

    @Override
    public DonorStatistics getStatistics() {
        int active   = donorRepository.countByStatus(Status.ACTIVE);
        int deceased = donorRepository.countByStatus(Status.DECEASED);
        int inactive = donorRepository.countByStatus(Status.INACTIVE);
        return new DonorStatistics(active, deceased, inactive, active + deceased + inactive);
    }

    

    private DonorDto toDto(Donor d) {
        return DonorDto.builder()
                .id(d.getId())
                .firstName(d.getFirstName())
                .lastName(d.getLastName())
                .birthDate(d.getBirthDate())
                .gender(d.getGender() != null ? d.getGender().name() : null)
                .bloodType(d.getBloodType() != null ? d.getBloodType().getDisplay() : null)
                .phone(d.getPhone())
                .email(d.getEmail())
                .address(d.getAddress())
                .institutionId(d.getInstitutionId())
                .institutionName(d.getInstitutionName())
                .status(d.getStatus() != null ? d.getStatus().name() : null)
                .notes(d.getNotes())
                .build();
    }

    private Donor toEntity(DonorDto dto) {
        Donor d = new Donor();
        d.setId(dto.getId());
        d.setFirstName(dto.getFirstName() != null ? dto.getFirstName().trim() : null);
        d.setLastName(dto.getLastName() != null ? dto.getLastName().trim() : null);
        d.setBirthDate(dto.getBirthDate());
        d.setGender(dto.getGender() != null ? Gender.valueOf(dto.getGender().toUpperCase()) : null);
        d.setBloodType(dto.getBloodType() != null ? BloodType.fromString(dto.getBloodType()) : null);
        d.setPhone(dto.getPhone());
        d.setEmail(dto.getEmail());
        d.setAddress(dto.getAddress());
        d.setInstitutionId(dto.getInstitutionId());
        d.setStatus(dto.getStatus() != null ? Status.valueOf(dto.getStatus().toUpperCase()) : Status.ACTIVE);
        d.setNotes(dto.getNotes());
        return d;
    }
}
