package com.backend.hastane.repository;

import com.backend.hastane.model.Prescription;
import lombok.Builder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface PrescriptionRepo
        extends JpaRepository<Prescription, Long> {

}
