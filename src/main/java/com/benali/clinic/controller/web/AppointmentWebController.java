package com.benali.clinic.controller.web;

import com.benali.clinic.dto.AppointmentRequestDTO;
import com.benali.clinic.model.Appointment;
import com.benali.clinic.model.AppointmentStatus;
import com.benali.clinic.model.Doctor;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Controller
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentWebController {

    private final RestClient clinicRestClient;

    @GetMapping
    public String list(@RequestParam(required = false) String name,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                       @RequestParam(required = false) AppointmentStatus status,
                       @RequestParam(required = false) Long doctorId,
                       Model model) {
        List<Appointment> appointments = findAllAppointments().stream()
                .filter(appointment -> name == null || name.isBlank()
                        || appointment.getPatientName().toLowerCase().contains(name.toLowerCase()))
                .filter(appointment -> date == null || appointment.getAppointmentDate().toLocalDate().equals(date))
                .filter(appointment -> status == null || appointment.getStatus() == status)
                .filter(appointment -> doctorId == null || Objects.equals(appointment.getDoctor().getId(), doctorId))
                .toList();

        model.addAttribute("appointments", appointments);
        model.addAttribute("doctors", findAllDoctors());
        model.addAttribute("statuses", AppointmentStatus.values());
        model.addAttribute("filterName", name);
        model.addAttribute("filterDate", date);
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterDoctorId", doctorId);
        return "appointments/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        prepareAppointmentForm(model, new AppointmentRequestDTO(), null);
        return "appointments/add";
    }

    @PostMapping("/add")
    public String addSubmit(@ModelAttribute AppointmentRequestDTO dto, Model model) {
        try {
            clinicRestClient.post()
                    .uri("/appointments")
                    .body(dto)
                    .retrieve()
                    .body(Appointment.class);
        } catch (RestClientResponseException e) {
            prepareAppointmentForm(model, dto, "Impossible de creer le rendez-vous. Verifiez la date et le medecin.");
            return "appointments/add";
        }
        return "redirect:/appointments";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("appointment", findAppointment(id));
        return "appointments/edit";
    }

    @PostMapping("/edit/{id}")
    public String editSubmit(@PathVariable Long id, @RequestParam String status, Model model) {
        try {
            clinicRestClient.put()
                    .uri("/appointments/{id}/status", id)
                    .body(java.util.Map.of("status", status))
                    .retrieve()
                    .body(Appointment.class);
        } catch (RestClientResponseException e) {
            model.addAttribute("appointment", findAppointment(id));
            model.addAttribute("error", "Ce rendez-vous ne peut plus etre modifie.");
            return "appointments/edit";
        }
        return "redirect:/appointments";
    }

    private void prepareAppointmentForm(Model model, AppointmentRequestDTO dto, String error) {
        model.addAttribute("doctors", findAllDoctors());
        model.addAttribute("dto", dto);
        model.addAttribute("error", error);
    }

    private Appointment findAppointment(Long id) {
        return clinicRestClient.get()
                .uri("/appointments/{id}", id)
                .retrieve()
                .body(Appointment.class);
    }

    private List<Appointment> findAllAppointments() {
        List<Appointment> appointments = clinicRestClient.get()
                .uri("/appointments")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return appointments == null ? List.of() : appointments;
    }

    private List<Doctor> findAllDoctors() {
        List<Doctor> doctors = clinicRestClient.get()
                .uri("/doctors")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return doctors == null ? List.of() : doctors;
    }
}
