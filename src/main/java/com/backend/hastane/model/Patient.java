
package com.backend.hastane.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

// src/main/java/com/backend/hastane/model/Patient.java
@Entity
@Table(name = "patients")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Patient {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* 1-1 ilişki: her User’ın tek Patient profili */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;                 // ← EKLENDİ

    private String firstName;
    private String lastName;

    /* Bu alanlar randevu tablosunda zaten varsa burada tutmak gereksiz;
       ama kalacaksa sorun değil. */
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String doctorFullName;
    @Transient
    public String getFullName() {
        return user.getFirstName() + " " + user.getLastName();
    }
}
