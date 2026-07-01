package com.benali.clinic.service;

import com.benali.clinic.dto.DoctorRequestDTO;
import com.benali.clinic.exception.*;
import com.benali.clinic.model.*;
import com.benali.clinic.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentRepository appointmentRepository;

    public List<Doctor> findAll() {
        return doctorRepository.findAll();
    }

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + id));
    }

    public List<Doctor> findBySpecialty(Long specialtyId) {
        Specialty specialty = specialtyRepository.findById(specialtyId)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found with id: " + specialtyId));
        return doctorRepository.findBySpecialty(specialty);
    }

    public Doctor create(DoctorRequestDTO dto) {
        if (dto.getFirstName() == null || dto.getFirstName().isBlank()) {
            throw new BadRequestException("Doctor first name is required");
        }
        if (dto.getLastName() == null || dto.getLastName().isBlank()) {
            throw new BadRequestException("Doctor last name is required");
        }
        if (dto.getSpecialtyId() == null) {
            throw new BadRequestException("Specialty is required");
        }
        Specialty specialty = specialtyRepository.findById(dto.getSpecialtyId())
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found with id: " + dto.getSpecialtyId()));
        Doctor doctor = Doctor.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .phone(dto.getPhone())
                .specialty(specialty)
                .build();
        return doctorRepository.save(doctor);
    }

    public Doctor update(Long id, DoctorRequestDTO dto) {
        Doctor existing = findById(id);
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setPhone(dto.getPhone());
        if (dto.getSpecialtyId() != null) {
            Specialty specialty = specialtyRepository.findById(dto.getSpecialtyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Specialty not found"));
            existing.setSpecialty(specialty);
        }
        return doctorRepository.save(existing);
    }

    public void delete(Long id) {
        Doctor doctor = findById(id);
        if (appointmentRepository.existsByDoctor(doctor)) {
            throw new ConflictException("Cannot delete doctor: they have existing appointments");
        }
        doctorRepository.delete(doctor);
    }
}
