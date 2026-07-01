package com.benali.clinic.service;

import com.benali.clinic.exception.*;
import com.benali.clinic.model.Specialty;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;

    public List<Specialty> findAll() {
        return specialtyRepository.findAll();
    }

    public Specialty findById(Long id) {
        return specialtyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialty not found with id: " + id));
    }

    public Specialty create(Specialty specialty) {
        if (specialty.getName() == null || specialty.getName().isBlank()) {
            throw new BadRequestException("Specialty name is required");
        }
        if (specialtyRepository.existsByName(specialty.getName())) {
            throw new ConflictException("Specialty with name '" + specialty.getName() + "' already exists");
        }
        return specialtyRepository.save(specialty);
    }

    public Specialty update(Long id, Specialty updated) {
        if (updated.getName() == null || updated.getName().isBlank()) {
            throw new BadRequestException("Specialty name is required");
        }
        Specialty existing = findById(id);
        existing.setName(updated.getName());
        return specialtyRepository.save(existing);
    }

    public void delete(Long id) {
        Specialty specialty = findById(id);
        if (doctorRepository.existsBySpecialty(specialty)) {
            throw new ConflictException("Cannot delete specialty: it has associated doctors");
        }
        specialtyRepository.delete(specialty);
    }
}
