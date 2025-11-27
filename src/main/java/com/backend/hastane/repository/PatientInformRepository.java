package com.backend.hastane.repository;


import com.backend.hastane.model.PatientInform;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;


public interface PatientInformRepository extends JpaRepository<PatientInform, Long> {
    /* ── Lookup */
    Optional<PatientInform> findByIdentity(String identity);
    boolean existsByIdentity(String identity);
    Optional<PatientInform> findByEmail(String email);
    boolean existsByEmail(String email);


    /* ── User ↔ Inform */
    Optional<PatientInform> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    boolean existsByUserId(Long userId);


    /* ── Paging search örnekleri */
    Page<PatientInform> findByNameContainingIgnoreCase(String name, Pageable p);
    Page<PatientInform> findBySurnameContainingIgnoreCase(String surname, Pageable p);
    Page<PatientInform> findByNameContainingIgnoreCaseAndSurnameContainingIgnoreCase(String n,String s,Pageable p);


    /* ── İlaç hatırlatıcı sorguları */
    List<PatientInform> findAllByMedicineDate(LocalDate d);
    List<PatientInform> findAllByMedicineDateBetween(LocalDate s, LocalDate e);
    List<PatientInform> findAllByMedicineDateAndMedicineTimeAfter(LocalDate d, LocalTime t);
    List<PatientInform> findAllByMedicineDateAndMedicineTimeBefore(LocalDate d, LocalTime t);
}