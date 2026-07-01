package com.benali.clinic.repository;

import com.benali.clinic.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDoctor(Doctor doctor);
    List<Appointment> findByStatus(AppointmentStatus status);
    List<Appointment> findByPatientNameContainingIgnoreCase(String name);
    List<Appointment> findByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);
    boolean existsByDoctorAndAppointmentDate(Doctor doctor, LocalDateTime date);
    boolean existsByDoctor(Doctor doctor);
}