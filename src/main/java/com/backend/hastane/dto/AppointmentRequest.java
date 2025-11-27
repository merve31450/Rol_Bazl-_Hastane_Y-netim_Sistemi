package com.backend.hastane.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.time.LocalTime;


public record AppointmentRequest(

        Long doctorId,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate date,

        @JsonFormat(pattern = "HH:mm[:ss]")
        LocalTime time
) {}
