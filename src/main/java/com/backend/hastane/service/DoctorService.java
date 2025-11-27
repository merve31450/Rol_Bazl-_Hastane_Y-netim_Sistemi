package com.backend.hastane.service;

import com.backend.hastane.dto.DoctorRequest;
import com.backend.hastane.dto.DoctorResponse;
import com.backend.hastane.dto.PatientBrief;
import com.backend.hastane.model.Doctor;
import com.backend.hastane.model.Role;
import com.backend.hastane.model.User;
import com.backend.hastane.repository.AppointmentRepository;
import com.backend.hastane.repository.DoctorRepository;
import com.backend.hastane.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository       doctors;
    private final UserRepository         users;
    private final AppointmentRepository  appointments;

    /* ───────── CREATE ───────── */
    @Transactional
    public DoctorResponse create(DoctorRequest req, Long userId) {

        User user = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Kullanıcı bulunamadı"));

        if (user.getRole() != Role.DOCTOR)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Bu kullanıcı doktor rolünde değil");

        String code;
        do {
            code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (doctors.existsByDoctorCode(code));

        Doctor saved = doctors.save(Doctor.builder()
                .user(user)
                .doctorCode(code)
                .firstName(req.firstName())
                .lastName(req.lastName())
                .department(req.department())
                .build());

        return toRes(saved);
    }

    /* ───────── UPDATE ───────── */
    @Transactional
    public DoctorResponse update(Long id, DoctorRequest req) {

        Doctor d = doctors.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doktor bulunamadı"));

        validateReq(req);

        d.setFirstName(req.firstName());
        d.setLastName(req.lastName());
        d.setDepartment(req.department());

        return toRes(doctors.save(d));
    }

    /* ───────── GET ONE ───────── */
    public DoctorResponse get(Long id) {
        return doctors.findById(id)
                .map(this::toRes)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doktor bulunamadı"));
    }

    /* LIST – sadece doktor rolündekiler */
    public List<DoctorResponse> list() {
        return doctors.findAllByUser_Role(Role.DOCTOR)
                .stream()
                .map(this::toRes)
                .toList();
    }

    /* ───────── DELETE ───────── */
    @Transactional
    public void delete(Long id) {
        if (!doctors.existsById(id))
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Doktor bulunamadı");
        doctors.deleteById(id);
    }

    /* ───────── PATIENT LIST ───────── */
    /**
     * Oturumdaki kullanıcının (userId) sahip olduğu doktor kaydını bulur
     * ve bu doktora ait benzersiz hasta ad-soyad listesini döner.
     */
    @Transactional(readOnly = true)
    public List<PatientBrief> listPatientsOfDoctor(Long userId) {

        Long doctorId = doctors.findByUser_Id(userId)          // user → doctor
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Doktor profili bulunamadı"))
                .getId();

        return appointments.findPatientsOfDoctor(doctorId);    // hasta listesi
    }

    /* ───────── Helpers ───────── */
    private void validateReq(DoctorRequest req) {
        if (!StringUtils.hasText(req.firstName()) ||
                !StringUtils.hasText(req.lastName())  ||
                !StringUtils.hasText(req.department())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Zorunlu alanlar boş");
        }
    }

    private DoctorResponse toRes(Doctor d) {
        return new DoctorResponse(
                d.getId(),
                d.getUser().getId(),   // userId
                d.getFirstName(),
                d.getLastName(),
                d.getDepartment()
        );
    }
}
