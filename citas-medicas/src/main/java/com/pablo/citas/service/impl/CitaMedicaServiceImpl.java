package com.pablo.citas.service.impl;

import com.pablo.citas.dto.CitaMedicaRequest;
import com.pablo.citas.dto.CitaMedicaResponse;
import com.pablo.citas.entity.CitaMedica;
import com.pablo.citas.exception.BusinessException;
import com.pablo.citas.exception.ResourceNotFoundException;
import com.pablo.citas.repository.CitaMedicaRepository;
import com.pablo.citas.service.CitaMedicaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CitaMedicaServiceImpl implements CitaMedicaService {

    private final CitaMedicaRepository repository;

    @Override
    public List<CitaMedicaResponse> listar() {
        log.info("Consultando todas las citas activas");
        return repository.findAllByActivoTrueOrderByFechaAscHoraAsc().stream().map(this::toResponse).toList();
    }

    @Override
    public CitaMedicaResponse obtenerPorId(Long id) {
        log.info("Consultando cita por id: {}", id);
        return toResponse(buscarActiva(id));
    }

    @Override
    public List<String> disponibilidad(String especialidad, LocalDate fecha) {
        log.info("Consultando disponibilidad para {} en {}", especialidad, fecha);
        List<String> base = new ArrayList<>(List.of("09:00", "10:00", "11:00", "12:00", "15:00", "16:00"));
        List<String> ocupados = repository.findAllByEspecialidadIgnoreCaseAndFechaAndActivoTrueOrderByHoraAsc(especialidad, fecha)
                .stream()
                .map(CitaMedica::getHora)
                .toList();
        return base.stream().filter(hora -> !ocupados.contains(hora)).toList();
    }

    @Override
    public CitaMedicaResponse crear(CitaMedicaRequest request) {
        validarDisponibilidad(null, request);
        String estado = request.getEstado() == null || request.getEstado().isBlank() ? "PROGRAMADA" : request.getEstado().trim().toUpperCase();
        CitaMedica cita = CitaMedica.builder()
                .paciente(request.getPaciente().trim())
                .especialidad(request.getEspecialidad().trim())
                .medico(request.getMedico().trim())
                .fecha(request.getFecha())
                .hora(request.getHora())
                .estado(estado)
                .activo(true)
                .build();
        CitaMedica guardada = repository.save(cita);
        log.info("Cita creada con id: {}", guardada.getId());
        return toResponse(guardada);
    }

    @Override
    public CitaMedicaResponse actualizar(Long id, CitaMedicaRequest request) {
        CitaMedica existente = buscarActiva(id);
        validarDisponibilidad(id, request);
        existente.setPaciente(request.getPaciente().trim());
        existente.setEspecialidad(request.getEspecialidad().trim());
        existente.setMedico(request.getMedico().trim());
        existente.setFecha(request.getFecha());
        existente.setHora(request.getHora());
        if (request.getEstado() != null && !request.getEstado().isBlank()) {
            existente.setEstado(request.getEstado().trim().toUpperCase());
        }
        CitaMedica actualizada = repository.save(existente);
        log.info("Cita actualizada con id: {}", actualizada.getId());
        return toResponse(actualizada);
    }

    @Override
    public void eliminar(Long id) {
        CitaMedica existente = buscarActiva(id);
        existente.setActivo(false);
        existente.setEstado("CANCELADA");
        repository.save(existente);
        log.info("Cita cancelada lógicamente con id: {}", id);
    }

    private CitaMedica buscarActiva(Long id) {
        return repository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una cita activa con id " + id));
    }

    private void validarDisponibilidad(Long idActual, CitaMedicaRequest request) {
        List<CitaMedica> citas = repository.findAllByEspecialidadIgnoreCaseAndFechaAndActivoTrueOrderByHoraAsc(request.getEspecialidad(), request.getFecha());
        boolean ocupada = citas.stream().anyMatch(cita ->
                cita.getMedico().equalsIgnoreCase(request.getMedico())
                        && cita.getHora().equalsIgnoreCase(request.getHora())
                        && (idActual == null || !cita.getId().equals(idActual)));
        if (ocupada) {
            throw new BusinessException("El horario ya se encuentra ocupado para el médico indicado");
        }
    }

    private CitaMedicaResponse toResponse(CitaMedica entity) {
        return CitaMedicaResponse.builder()
                .id(entity.getId())
                .paciente(entity.getPaciente())
                .especialidad(entity.getEspecialidad())
                .medico(entity.getMedico())
                .fecha(entity.getFecha())
                .hora(entity.getHora())
                .estado(entity.getEstado())
                .build();
    }
}
