package com.backend.hastane.repository;

import com.backend.hastane.dto.PatientBrief;
import com.backend.hastane.model.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /* --- Mevcut metotlar --- */
    Page<Appointment> findByPatientId(Long patientId, Pageable pageable);
    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    boolean existsByDoctorIdAndDateAndTime(Long doctorId, LocalDate date, LocalTime time);
    boolean existsByDoctor_IdAndDateAndTime(Long doctorId, LocalDate date, LocalTime time);
    boolean existsByPatient_IdAndDateAndTime(Long patientId, LocalDate date, LocalTime time);

    List<Appointment> findAllByPatient_IdOrderByDateDescTimeDesc(Long patientId);
    List<Appointment> findAllByDoctor_IdOrderByDateDescTimeDesc(Long doctorId);

    /* --- Doktorun takip ettiği hastalar --- */
    @Query("""
        select distinct new com.backend.hastane.dto.PatientBrief(
               p.id,
               u.firstName,
               u.lastName)
        from Appointment a
        join a.patient p
        join p.user u
        where a.doctor.id = :doctorId
    """)
    List<PatientBrief> findPatientsOfDoctor(@Param("doctorId") Long doctorId);

    /* --- Doktorun randevuları (hasta bilgileri fetch) --- */
    @Query("""
        select a
        from  Appointment a
          join fetch a.patient p
          join fetch p.user u
        where a.doctor.id = :doctorId
        order by a.date desc, a.time desc
    """)
    List<Appointment> fetchAllByDoctor(@Param("doctorId") Long doctorId);
}
