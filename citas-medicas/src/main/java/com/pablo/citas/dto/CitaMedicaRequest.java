package com.pablo.citas.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CitaMedicaRequest {

    @NotBlank(message = "El paciente es obligatorio")
    @Size(max = 100, message = "El paciente no puede superar 100 caracteres")
    private String paciente;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 80, message = "La especialidad no puede superar 80 caracteres")
    private String especialidad;

    @NotBlank(message = "El médico es obligatorio")
    @Size(max = 100, message = "El médico no puede superar 100 caracteres")
    private String medico;

    @NotNull(message = "La fecha es obligatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    @NotBlank(message = "La hora es obligatoria")
    @Pattern(regexp = "^([01]\d|2[0-3]):[0-5]\d$", message = "La hora debe tener formato HH:mm")
    private String hora;

    @Size(max = 30, message = "El estado no puede superar 30 caracteres")
    private String estado;
}
