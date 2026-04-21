package com.pablo.ordenes.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdenCompraRequest {

    @NotBlank(message = "El cliente es obligatorio")
    @Size(max = 100, message = "El cliente no puede superar 100 caracteres")
    private String cliente;

    @NotBlank(message = "La mascota es obligatoria")
    @Size(max = 50, message = "La mascota no puede superar 50 caracteres")
    private String mascota;

    @NotBlank(message = "El producto es obligatorio")
    @Size(max = 100, message = "El producto no puede superar 100 caracteres")
    private String producto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser mayor o igual a 1")
    private Integer cantidad;

    @NotNull(message = "El monto total es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto total debe ser mayor que 0")
    private BigDecimal montoTotal;

    @Size(max = 30, message = "El estado no puede superar 30 caracteres")
    private String estado;

    @NotNull(message = "La fecha de la orden es obligatoria")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaOrden;
}
