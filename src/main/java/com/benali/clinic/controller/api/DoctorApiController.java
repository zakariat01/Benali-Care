package com.benali.clinic.controller.api;

import com.benali.clinic.dto.DoctorRequestDTO;
import com.benali.clinic.model.Doctor;
import com.benali.clinic.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
public class DoctorApiController {

    private final DoctorService doctorService;

    @GetMapping
    public List<Doctor> getAll() {
        return doctorService.findAll();
    }

    @GetMapping("/{id}")
    public Doctor getById(@PathVariable Long id) {
        return doctorService.findById(id);
    }

    @GetMapping("/specialty/{id}")
    public List<Doctor> getBySpecialty(@PathVariable Long id) {
        return doctorService.findBySpecialty(id);
    }

    @PostMapping
    public ResponseEntity<Doctor> create(@RequestBody DoctorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(doctorService.create(dto));
    }

    @PutMapping("/{id}")
    public Doctor update(@PathVariable Long id, @RequestBody DoctorRequestDTO dto) {
        return doctorService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        doctorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}