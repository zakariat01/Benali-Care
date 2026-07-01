package com.benali.clinic.dto;

import lombok.Data;

@Data
public class DoctorRequestDTO {
    private String firstName;
    private String lastName;
    private String phone;
    private Long specialtyId;
}