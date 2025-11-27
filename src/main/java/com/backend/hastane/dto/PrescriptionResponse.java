package com.backend.hastane.dto;

import java.time.LocalDate;

public record PrescriptionResponse(Long id,
                                   String patientFullName,
                                   String doctorFullName,
                                   LocalDate date) {}