package com.pablo.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitaMedicaResponse {
    private Long id;
    private String paciente;
    private String especialidad;
    private String medico;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;
    private String hora;
    private String estado;
}
