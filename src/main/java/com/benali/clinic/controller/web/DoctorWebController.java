package com.benali.clinic.controller.web;

import com.benali.clinic.dto.DoctorRequestDTO;
import com.benali.clinic.model.Doctor;
import com.benali.clinic.model.Specialty;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/doctors")
@RequiredArgsConstructor
public class DoctorWebController {

    private final RestClient clinicRestClient;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("doctors", findAllDoctors());
        return "doctors/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("specialties", findAllSpecialties());
        model.addAttribute("dto", new DoctorRequestDTO());
        return "doctors/add";
    }

    @PostMapping("/add")
    public String addSubmit(@ModelAttribute DoctorRequestDTO dto) {
        clinicRestClient.post()
                .uri("/doctors")
                .body(dto)
                .retrieve()
                .body(Doctor.class);
        return "redirect:/doctors";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Doctor doctor = clinicRestClient.get()
                .uri("/doctors/{id}", id)
                .retrieve()
                .body(Doctor.class);
        DoctorRequestDTO dto = new DoctorRequestDTO();
        if (doctor != null) {
            dto.setFirstName(doctor.getFirstName());
            dto.setLastName(doctor.getLastName());
            dto.setPhone(doctor.getPhone());
            dto.setSpecialtyId(doctor.getSpecialty().getId());
        }
        model.addAttribute("doctor", doctor);
        model.addAttribute("dto", dto);
        model.addAttribute("specialties", findAllSpecialties());
        return "doctors/edit";
    }

    @PostMapping("/edit/{id}")
    public String editSubmit(@PathVariable Long id, @ModelAttribute DoctorRequestDTO dto) {
        clinicRestClient.put()
                .uri("/doctors/{id}", id)
                .body(dto)
                .retrieve()
                .body(Doctor.class);
        return "redirect:/doctors";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clinicRestClient.delete()
                    .uri("/doctors/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            redirectAttributes.addFlashAttribute("error",
                    "Impossible de supprimer ce medecin: il possede des rendez-vous.");
        }
        return "redirect:/doctors";
    }

    private List<Doctor> findAllDoctors() {
        List<Doctor> doctors = clinicRestClient.get()
                .uri("/doctors")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return doctors == null ? List.of() : doctors;
    }

    private List<Specialty> findAllSpecialties() {
        List<Specialty> specialties = clinicRestClient.get()
                .uri("/specialties")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return specialties == null ? List.of() : specialties;
    }
}
