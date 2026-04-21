package com.pablo.citas.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "CITAS_MEDICAS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitaMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String paciente;

    @Column(nullable = false, length = 80)
    private String especialidad;

    @Column(nullable = false, length = 100)
    private String medico;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false, length = 5)
    private String hora;

    @Column(nullable = false, length = 30)
    private String estado;

    @Column(nullable = false)
    private Boolean activo;
}
