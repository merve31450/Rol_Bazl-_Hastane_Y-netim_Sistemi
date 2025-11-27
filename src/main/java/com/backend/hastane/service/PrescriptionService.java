package com.backend.hastane.service;

import com.backend.hastane.dto.PrescriptionRequest;
import com.backend.hastane.dto.PrescriptionResponse;
import com.backend.hastane.model.Prescription;
import com.backend.hastane.model.Role;
import com.backend.hastane.model.User;
import com.backend.hastane.repository.PrescriptionRepo;
import com.backend.hastane.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
@Builder
@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepo repo;
    private final UserRepository    userRepo;

    /* ---------- REÇETE OLUŞTUR ---------- */
    public PrescriptionResponse create(PrescriptionRequest dto, Long doctorId) {

        User doctor = userRepo.findById(doctorId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Doktor bulunamadı"));

        User patient = userRepo.findById(dto.patientId())
                .filter(u -> u.getRole() == Role.PATIENT)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Hasta bulunamadı"));

        Prescription p = Prescription.builder()
                .patient(patient)
                .doctor(doctor)
                .date(LocalDate.now())
                .content(dto.content())
                .build();

        repo.save(p);
        return map(p);
    }

    /* ---------- PDF ---------- */
    public byte[] pdf(Long id) throws Exception {

        Prescription p = repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Reçete bulunamadı"));

        try (var out = new ByteArrayOutputStream()) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);

            doc.open();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");

            doc.add(new Paragraph("Reçete (" + p.getDate().format(fmt) + ")"));
            doc.add(new Paragraph("Hasta  : " + fullName(p.getPatient())));
            doc.add(new Paragraph("Doktor : " + fullName(p.getDoctor())));
            doc.add(new Paragraph("------------------------------------"));
            doc.add(new Paragraph(p.getContent()));
            doc.close();

            return out.toByteArray();
        }
    }

    /* ---------- MAP ---------- */
    private PrescriptionResponse map(Prescription p) {
        return new PrescriptionResponse(
                p.getId(),
                fullName(p.getPatient()),
                fullName(p.getDoctor()),
                p.getDate());
    }

    /* ---------- HELPERS ---------- */
    private static String fullName(User u) {
        return u.getFirstName() + " " + u.getLastName();
    }
}
