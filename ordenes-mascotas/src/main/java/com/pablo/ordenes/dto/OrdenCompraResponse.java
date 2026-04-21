package com.pablo.ordenes.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenCompraResponse {
    private Long id;
    private String cliente;
    private String mascota;
    private String producto;
    private Integer cantidad;
    private BigDecimal montoTotal;
    private String estado;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaOrden;
}
