package com.benali.clinic.controller.api;

import com.benali.clinic.model.Specialty;
import com.benali.clinic.service.SpecialtyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/specialties")
@RequiredArgsConstructor
public class SpecialtyApiController {

    private final SpecialtyService specialtyService;

    @GetMapping
    public List<Specialty> getAll() {
        return specialtyService.findAll();
    }

    @GetMapping("/{id}")
    public Specialty getById(@PathVariable Long id) {
        return specialtyService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Specialty> create(@RequestBody Specialty specialty) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(specialtyService.create(specialty));
    }

    @PutMapping("/{id}")
    public Specialty update(@PathVariable Long id, @RequestBody Specialty specialty) {
        return specialtyService.update(id, specialty);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        specialtyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}