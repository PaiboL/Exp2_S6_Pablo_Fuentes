package com.pablo.citas.controller;

import com.pablo.citas.dto.CitaMedicaRequest;
import com.pablo.citas.dto.CitaMedicaResponse;
import com.pablo.citas.service.CitaMedicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/citas")
@RequiredArgsConstructor
@Slf4j
public class CitaMedicaController {

    private final CitaMedicaService service;

    @GetMapping
    public ResponseEntity<List<CitaMedicaResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitaMedicaResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @GetMapping("/disponibilidad")
    public ResponseEntity<Map<String, Object>> disponibilidad(@RequestParam String especialidad, @RequestParam LocalDate fecha) {
        return ResponseEntity.ok(Map.of(
                "especialidad", especialidad,
                "fecha", fecha,
                "horariosDisponibles", service.disponibilidad(especialidad, fecha)
        ));
    }

    @PostMapping
    public ResponseEntity<CitaMedicaResponse> crear(@Valid @RequestBody CitaMedicaRequest request) {
        log.debug("Programando cita para paciente {}", request.getPaciente());
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitaMedicaResponse> actualizar(@PathVariable Long id, @Valid @RequestBody CitaMedicaRequest request) {
        return ResponseEntity.ok(service.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
