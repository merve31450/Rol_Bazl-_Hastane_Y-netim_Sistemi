package com.backend.hastane.dto;

import com.backend.hastane.model.Appointment;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;


public record AppointmentResponse(
        Long id,
        Long patientId,
        String patientFullName,
        Long doctorId,
        String doctorFullName,
        LocalDate date,
        LocalTime time,
        Appointment.Status status
) {
    public static AppointmentResponse toDto(Appointment a) {
        return new AppointmentResponse(
                a.getId(),
                a.getPatient().getId(),
                a.getPatient().getUser().getFirstName() + " " +
                        a.getPatient().getUser().getLastName(),          // ← burası
                a.getDoctor().getId(),
                a.getDoctor().getUser().getFirstName() + " " +
                        a.getDoctor().getUser().getLastName(),
                a.getDate(),
                a.getTime(),
                a.getStatus()
        );
    }

}
