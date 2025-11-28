package com.pruebapback.pruebapBack.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonBackReference;

@Entity
@Table(name = "detalle")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Detalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maestro_id", nullable = false)
    @JsonBackReference
    private Maestro maestro;

    @Column(nullable = false, length = 10)
    private String type;

    @Column(nullable = false, length = 60)
    private String organization;

    @Column(name = "acquired_credential", nullable = false, length = 100)
    private String acquiredCredential;

    @Column(nullable = false)
    private Integer year;
}