package com.backend.hastane.dto;

public record PatientFormResponse(
        Long id,
        String identity,
        String firstName,
        String lastName,
        String email,
        String phone,
        String address,
        String alergy,
        String diases,
        String medicine,
        String medicineDate,
        String medicineTime,
        String birthDate
) {}

