package com.benali.clinic.controller.web;

import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeWebController {

    private final RestClient clinicRestClient;

    @GetMapping("/")
    public String dashboard(Model model) {
        List<?> doctors = clinicRestClient.get()
                .uri("/doctors")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        List<Appointment> todayAppointments = clinicRestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/appointments/date")
                        .queryParam("date", LocalDate.now())
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        List<Appointment> scheduledAppointments = findByStatus(AppointmentStatus.SCHEDULED);
        List<Appointment> cancelledAppointments = findByStatus(AppointmentStatus.CANCELLED);

        model.addAttribute("totalDoctors", doctors == null ? 0 : doctors.size());
        model.addAttribute("todayAppointments", todayAppointments == null ? List.of() : todayAppointments);
        model.addAttribute("pendingCount", scheduledAppointments.size());
        model.addAttribute("cancelledCount", cancelledAppointments.size());
        model.addAttribute("currentDate", LocalDate.now());
        return "index";
    }

    private List<Appointment> findByStatus(AppointmentStatus status) {
        List<Appointment> appointments = clinicRestClient.get()
                .uri("/appointments/status/{status}", status)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return appointments == null ? List.of() : appointments;
    }
}
