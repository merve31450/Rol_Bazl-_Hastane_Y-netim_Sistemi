package com.backend.hastane.repository;

import com.backend.hastane.model.Doctor;
import com.backend.hastane.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /* user.role = DOCTOR olan kayıtları getirir */
    List<Doctor> findAllByUser_Role(Role role);

    boolean existsByDoctorCode(String code);
    Optional<Doctor> findByUserIdAndUser_Role(Long userId, Role role);
    Optional<Doctor> findByUser_Id(Long userId);

}

