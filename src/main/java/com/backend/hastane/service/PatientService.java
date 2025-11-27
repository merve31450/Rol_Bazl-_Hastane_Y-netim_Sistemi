package com.backend.hastane.service;

import com.backend.hastane.dto.PatientRequest;
import com.backend.hastane.dto.PatientResponse;
import com.backend.hastane.model.Patient;
import com.backend.hastane.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patients;

    public PatientResponse create(PatientRequest req) {
        validateReq(req);

        Patient saved = patients.save(Patient.builder()
                .firstName(req.firstName())
                .lastName(req.lastName())
                .appointmentDate(req.appointmentDate())
                .appointmentTime(req.appointmentTime())
                .doctorFullName(req.doctorFullName())
                .build());

        return toRes(saved);
    }

    public List<PatientResponse> list() {
        return patients.findAll().stream().map(this::toRes).toList();
    }

    private void validateReq(PatientRequest req) {
        if (!StringUtils.hasText(req.firstName())
                || !StringUtils.hasText(req.lastName())
                || req.appointmentDate() == null
                || req.appointmentTime() == null
                || !StringUtils.hasText(req.doctorFullName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Zorunlu alanlar boş");
        }
    }

    private PatientResponse toRes(Patient p) {
        return new PatientResponse(
                p.getId(),
                p.getFirstName(),
                p.getLastName(),
                p.getAppointmentDate(),
                p.getAppointmentTime(),
                p.getDoctorFullName()
        );
    }
}
