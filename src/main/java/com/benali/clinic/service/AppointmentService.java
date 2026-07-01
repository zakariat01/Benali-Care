package com.benali.clinic.service;

import com.benali.clinic.dto.AppointmentRequestDTO;
import com.benali.clinic.exception.*;
import com.benali.clinic.model.*;
import com.benali.clinic.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + id));
    }

    public List<Appointment> findByDoctor(Long doctorId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + doctorId));
        return appointmentRepository.findByDoctor(doctor);
    }

    public List<Appointment> findByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        return appointmentRepository.findByAppointmentDateBetween(start, end);
    }

    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status);
    }

    public List<Appointment> searchByName(String name) {
        return appointmentRepository.findByPatientNameContainingIgnoreCase(name);
    }

    public List<Appointment> findTodayAppointments() {
        return findByDate(LocalDate.now());
    }

    public Appointment create(AppointmentRequestDTO dto) {
        if (dto.getPatientName() == null || dto.getPatientName().isBlank()) {
            throw new BadRequestException("Patient name is required");
        }
        if (dto.getAppointmentDate() == null) {
            throw new BadRequestException("Appointment date is required");
        }
        if (dto.getDoctorId() == null) {
            throw new BadRequestException("Doctor is required");
        }
        // Rule 1: Cannot be in the past
        if (dto.getAppointmentDate().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Appointment date cannot be in the past");
        }
        // Find doctor
        Doctor doctor = doctorRepository.findById(dto.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found with id: " + dto.getDoctorId()));
        // Rule 2: No double booking at same time
        if (appointmentRepository.existsByDoctorAndAppointmentDate(doctor, dto.getAppointmentDate())) {
            throw new ConflictException("Doctor already has an appointment at this exact time");
        }
        Appointment appointment = Appointment.builder()
                .patientName(dto.getPatientName())
                .patientPhone(dto.getPatientPhone())
                .appointmentDate(dto.getAppointmentDate())
                .status(AppointmentStatus.SCHEDULED)
                .doctor(doctor)
                .build();
        return appointmentRepository.save(appointment);
    }

    public Appointment updateStatus(Long id, AppointmentStatus newStatus) {
        Appointment appointment = findById(id);
        if (newStatus == null || newStatus == AppointmentStatus.SCHEDULED) {
            throw new BadRequestException("New status must be DONE or CANCELLED");
        }
        // Rule 3: Cannot modify if already DONE or CANCELLED
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BadRequestException("Cannot modify appointment: status is already "
                    + appointment.getStatus());
        }
        appointment.setStatus(newStatus);
        return appointmentRepository.save(appointment);
    }

    public void delete(Long id) {
        Appointment appointment = findById(id);
        appointmentRepository.delete(appointment);
    }

    public long countAll() {
        return appointmentRepository.count();
    }

    public long countByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatus(status).size();
    }
}
