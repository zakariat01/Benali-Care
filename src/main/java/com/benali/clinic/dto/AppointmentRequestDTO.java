package com.benali.clinic.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Data
public class AppointmentRequestDTO {
    private String patientName;
    private String patientPhone;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime appointmentDate;

    private Long doctorId;
}
