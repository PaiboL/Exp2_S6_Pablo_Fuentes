package com.pablo.ordenes.service.impl;

import com.pablo.ordenes.dto.OrdenCompraRequest;
import com.pablo.ordenes.dto.OrdenCompraResponse;
import com.pablo.ordenes.entity.OrdenCompra;
import com.pablo.ordenes.exception.ResourceNotFoundException;
import com.pablo.ordenes.repository.OrdenCompraRepository;
import com.pablo.ordenes.service.OrdenCompraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrdenCompraServiceImpl implements OrdenCompraService {

    private final OrdenCompraRepository repository;

    @Override
    public List<OrdenCompraResponse> listar() {
        log.info("Consultando todas las órdenes activas");
        return repository.findAllByActivoTrueOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    @Override
    public OrdenCompraResponse obtenerPorId(Long id) {
        log.info("Consultando orden por id: {}", id);
        return toResponse(buscarActiva(id));
    }

    @Override
    public String obtenerEstado(Long id) {
        log.info("Consultando estado de la orden: {}", id);
        return buscarActiva(id).getEstado();
    }

    @Override
    public OrdenCompraResponse crear(OrdenCompraRequest request) {
        String estado = request.getEstado() == null || request.getEstado().isBlank() ? "CREADA" : request.getEstado().trim().toUpperCase();
        OrdenCompra orden = OrdenCompra.builder()
                .cliente(request.getCliente().trim())
                .mascota(request.getMascota().trim())
                .producto(request.getProducto().trim())
                .cantidad(request.getCantidad())
                .montoTotal(request.getMontoTotal())
                .estado(estado)
                .fechaOrden(request.getFechaOrden())
                .activo(true)
                .build();
        OrdenCompra guardada = repository.save(orden);
        log.info("Orden creada con id: {}", guardada.getId());
        return toResponse(guardada);
    }

    @Override
    public OrdenCompraResponse actualizar(Long id, OrdenCompraRequest request) {
        OrdenCompra existente = buscarActiva(id);
        existente.setCliente(request.getCliente().trim());
        existente.setMascota(request.getMascota().trim());
        existente.setProducto(request.getProducto().trim());
        existente.setCantidad(request.getCantidad());
        existente.setMontoTotal(request.getMontoTotal());
        existente.setFechaOrden(request.getFechaOrden());
        if (request.getEstado() != null && !request.getEstado().isBlank()) {
            existente.setEstado(request.getEstado().trim().toUpperCase());
        }
        OrdenCompra actualizada = repository.save(existente);
        log.info("Orden actualizada con id: {}", actualizada.getId());
        return toResponse(actualizada);
    }

    @Override
    public void eliminar(Long id) {
        OrdenCompra existente = buscarActiva(id);
        existente.setActivo(false);
        existente.setEstado("ELIMINADA");
        repository.save(existente);
        log.info("Orden eliminada lógicamente con id: {}", id);
    }

    private OrdenCompra buscarActiva(Long id) {
        return repository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una orden activa con id " + id));
    }

    private OrdenCompraResponse toResponse(OrdenCompra entity) {
        return OrdenCompraResponse.builder()
                .id(entity.getId())
                .cliente(entity.getCliente())
                .mascota(entity.getMascota())
                .producto(entity.getProducto())
                .cantidad(entity.getCantidad())
                .montoTotal(entity.getMontoTotal())
                .estado(entity.getEstado())
                .fechaOrden(entity.getFechaOrden())
                .build();
    }
}
