package com.backend.hastane.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doctors",
        uniqueConstraints = @UniqueConstraint(columnNames = {"doctorCode","user_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Doctor {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* Doktor → User (bire-bir, zorunlu) */
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(nullable = false, unique = true)
    private String doctorCode;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String department;
}
