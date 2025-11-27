package com.backend.hastane.model;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;


@Entity
@Table(name = "patient_informs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PatientInform {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true)
    private String identity; // TC


    @Column(nullable = false) private String name;
    @Column(nullable = false) private String surname;
    @Column(nullable = false) private String email;
    @Column(nullable = false) private String phone;
    @Column(nullable = false) private String address;


    @Column private String alergy;
    @Column private String diases;
    @Column private String medicine;
    @Column private LocalDate medicineDate;
    @Column private LocalTime medicineTime;
    @Column(nullable = false) private LocalDate birthDate;


    /* ️🔑 Her hasta ↔ tek kullanıcı */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}