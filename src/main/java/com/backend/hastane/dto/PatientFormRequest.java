



package com.backend.hastane.dto;

public record PatientFormRequest(
        String identity,         // TC Kimlik No
        String phone,
        String address,
        String alergy,
        String diases,
        String medicine,
        String medicineDate,     // yyyy-MM-dd
        String medicineTime,     // HH:mm
        String birthDate         // yyyy-MM-dd
) {}

