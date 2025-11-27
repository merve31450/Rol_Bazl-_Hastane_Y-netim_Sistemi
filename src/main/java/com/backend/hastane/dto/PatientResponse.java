package com.backend.hastane.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record PatientResponse(
        Long id,
        String firstName,
        String lastName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        String doctorFullName
) {}
