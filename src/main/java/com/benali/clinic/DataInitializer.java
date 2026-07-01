package com.benali.clinic;

import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import com.benali.clinic.model.Doctor;
import com.benali.clinic.model.Specialty;
import com.benali.clinic.repository.AppointmentRepository;
import com.benali.clinic.repository.DoctorRepository;
import com.benali.clinic.repository.SpecialtyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SpecialtyRepository specialtyRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    @Override
    public void run(String... args) {
        if (specialtyRepository.count() > 0) {
            return;
        }

        Specialty cardio = specialtyRepository.save(Specialty.builder().name("Cardiologie").build());
        Specialty dermato = specialtyRepository.save(Specialty.builder().name("Dermatologie").build());
        Specialty neuro = specialtyRepository.save(Specialty.builder().name("Neurologie").build());

        Doctor benali = doctorRepository.save(Doctor.builder()
                .firstName("Safia")
                .lastName("Benali")
                .phone("0612345678")
                .specialty(cardio)
                .build());
        Doctor idrissi = doctorRepository.save(Doctor.builder()
                .firstName("Mohamed")
                .lastName("Idrissi")
                .phone("0661234567")
                .specialty(dermato)
                .build());
        doctorRepository.save(Doctor.builder()
                .firstName("Amina")
                .lastName("Saidi")
                .phone("0633456789")
                .specialty(neuro)
                .build());

        LocalDateTime tomorrow = LocalDateTime.now()
                .plusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        appointmentRepository.save(Appointment.builder()
                .patientName("Karim Mansouri")
                .patientPhone("0612111222")
                .appointmentDate(tomorrow)
                .status(AppointmentStatus.SCHEDULED)
                .doctor(benali)
                .build());

        appointmentRepository.save(Appointment.builder()
                .patientName("Fatima Zohra El Amrani")
                .patientPhone("0661333444")
                .appointmentDate(tomorrow.withHour(11))
                .status(AppointmentStatus.SCHEDULED)
                .doctor(idrissi)
                .build());

        System.out.println("Sample data loaded successfully.");
    }
}
