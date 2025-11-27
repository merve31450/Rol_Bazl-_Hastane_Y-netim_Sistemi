package com.backend.hastane.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record PatientRequest(
        String firstName,
        String lastName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        String doctorFullName,
        String status
) {}
