// src/main/java/com/backend/hastane/dto/DoctorResponse.java
package com.backend.hastane.dto;

public record DoctorResponse(
        Long id,
        Long userId,
        String firstName,
        String lastName,
        String department
) {}
