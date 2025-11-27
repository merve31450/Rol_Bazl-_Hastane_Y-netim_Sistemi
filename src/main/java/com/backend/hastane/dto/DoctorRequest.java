// src/main/java/com/backend/hastane/dto/DoctorRequest.java
package com.backend.hastane.dto;

public record DoctorRequest(

        String firstName,
        String lastName,
        String department
) {}
