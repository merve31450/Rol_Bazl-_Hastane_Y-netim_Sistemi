package com.backend.hastane.service;

import com.backend.hastane.dto.*;
import com.backend.hastane.model.*;
import com.backend.hastane.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository repo;
    private final DoctorRepository      doctorRepo;
    private final PatientRepository     patientRepo;

    /* ── yardımcılar ── */
    private Patient getPatientByUserId(Long userId) {
        return patientRepo.findByUser_Id(userId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Hasta bulunamadı"));
    }
    private Doctor getDoctor(Long id) {
        return doctorRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Doktor bulunamadı"));
    }

    /* ───────── 1) CREATE ───────── */
    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest r, Long userId) {

        // HASTA VAR MI? Yoksa yeni oluştur ✨
        Patient patient = patientRepo.findByUser_Id(userId)
                .orElseGet(() -> patientRepo.save(Patient.builder()
                        .user(User.builder().id(userId).build())
                        .firstName("Ad")         // placeholder — JWT'den alınabilir
                        .lastName("Soyad")
                        .build()));

        Doctor doctor = getDoctor(r.doctorId());

        validate(r, patient.getId(), doctor.getId(), false);

        Appointment saved = repo.save(Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .date(r.date())
                .time(r.time())
                .status(Appointment.Status.PENDING)
                .build());

        return toRes(saved);
    }


    /* ───────── 2) UPDATE ───────── */
    @Transactional
    public AppointmentResponse update(Long id, AppointmentRequest r,
                                      Long sessionUserId, Role sessionRole) {

        Appointment a = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Randevu yok"));

        if (a.getStatus() == Appointment.Status.FINAL)
            throw new ResponseStatusException(BAD_REQUEST, "Final randevu değiştirilemez");

        /* kimlik kontrolleri */
        boolean ownerPatient = sessionRole == Role.PATIENT &&
                a.getPatient().getUser().getId().equals(sessionUserId);
        boolean ownerDoctor  = sessionRole == Role.DOCTOR &&
                a.getDoctor().getUser().getId().equals(sessionUserId);
        if (!ownerPatient && !ownerDoctor)
            throw new ResponseStatusException(FORBIDDEN, "Yetkisiz");

        /* null alanlar eski değerini korusun */
        LocalDate newDate = (r.date()     != null) ? r.date()     : a.getDate();
        LocalTime newTime = (r.time()     != null) ? r.time()     : a.getTime();
        Long      newDoc  = (r.doctorId() != null) ? r.doctorId() : a.getDoctor().getId();

        validate(new AppointmentRequest(newDoc, newDate, newTime),
                a.getPatient().getId(), newDoc, true);

        if (!newDoc.equals(a.getDoctor().getId()))
            a.setDoctor(getDoctor(newDoc));

        a.setDate(newDate);
        a.setTime(newTime);
        a.setStatus(Appointment.Status.PENDING);

        return toRes(repo.save(a));
    }

    /* ───────── 2.b) DOKTOR ONAY / RED ───────── */
    @Transactional
    public AppointmentResponse changeStatus(Long apptId, Long doctorUserId,
                                            Appointment.Status st) {

        Appointment a = repo.findById(apptId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Randevu yok"));

        if (!a.getDoctor().getUser().getId().equals(doctorUserId))
            throw new ResponseStatusException(FORBIDDEN, "Yetkisiz");
        if (a.getStatus() == Appointment.Status.FINAL)
            throw new ResponseStatusException(BAD_REQUEST, "Final randevu değiştirilemez");

        a.setStatus(st);
        return toRes(repo.save(a));
    }

    /* ───────── 3) LIST (patient) ───────── */
    public List<AppointmentResponse> listForPatient(Long sessionUserId) {
        Long patientId = getPatientByUserId(sessionUserId).getId();
        return repo.findAllByPatient_IdOrderByDateDescTimeDesc(patientId)
                .stream()
                .map(this::toRes)
                .toList();
    }

    /* ───────── 4) LIST (doctor) ───────── */
    /* ───────── 4) LIST (doctor) ───────── */
    public List<AppointmentResponse> listForDoctor(Long doctorUserId) {

        Long docId = doctorRepo.findByUser_Id(doctorUserId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND,"Doktor yok"))
                .getId();

        return repo.fetchAllByDoctor(docId)        // ★ eski isim yerine bu
                .stream()
                .map(this::toRes)
                .toList();
    }

    /* ───────── 5) DELETE ───────── */
    public void deleteByOwner(Long id, Long sessionUserId, Role sessionRole) {
        Appointment a = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Randevu yok"));

        if (a.getStatus() == Appointment.Status.FINAL)
            throw new ResponseStatusException(BAD_REQUEST, "Final randevu silinemez");

        boolean ownerPatient = sessionRole == Role.PATIENT &&
                a.getPatient() != null &&
                a.getPatient().getUser().getId().equals(sessionUserId);

        boolean ownerDoctor  = sessionRole == Role.DOCTOR  &&
                a.getDoctor()  != null &&
                a.getDoctor().getUser().getId().equals(sessionUserId);

        if (!(ownerPatient || ownerDoctor))
            throw new ResponseStatusException(FORBIDDEN, "Yetkisiz");

        repo.delete(a);
    }


    /* DTO helper */
    private AppointmentResponse toRes(Appointment a) {

        String doctorName  = a.getDoctor()  == null ? "—"
                : a.getDoctor().getUser().getFirstName() + " " +
                a.getDoctor().getUser().getLastName();

        String patientName = a.getPatient() == null ? "—"
                : a.getPatient().getUser().getFirstName() + " " +
                a.getPatient().getUser().getLastName();

        return new AppointmentResponse(
                a.getId(),
                a.getPatient() == null ? null : a.getPatient().getId(),
                patientName,
                a.getDoctor()  == null ? null : a.getDoctor().getId(),
                doctorName,
                a.getDate(),
                a.getTime(),
                a.getStatus()
        );
    }


    /* Merkezî doğrulama (senin kod) */
    private void validate(AppointmentRequest r, Long patientId,
                          Long doctorId, boolean isUpdate) {
        // ...
    }
}
