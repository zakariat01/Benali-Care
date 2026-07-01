package com.benali.clinic.repository;

import com.benali.clinic.model.Doctor;
import com.benali.clinic.model.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findBySpecialty(Specialty specialty);
    boolean existsBySpecialty(Specialty specialty);
}