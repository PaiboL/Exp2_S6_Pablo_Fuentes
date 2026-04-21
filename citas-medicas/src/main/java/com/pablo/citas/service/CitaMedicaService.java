package com.pablo.citas.service;

import com.pablo.citas.dto.CitaMedicaRequest;
import com.pablo.citas.dto.CitaMedicaResponse;

import java.time.LocalDate;
import java.util.List;

public interface CitaMedicaService {
    List<CitaMedicaResponse> listar();
    CitaMedicaResponse obtenerPorId(Long id);
    List<String> disponibilidad(String especialidad, LocalDate fecha);
    CitaMedicaResponse crear(CitaMedicaRequest request);
    CitaMedicaResponse actualizar(Long id, CitaMedicaRequest request);
    void eliminar(Long id);
}
