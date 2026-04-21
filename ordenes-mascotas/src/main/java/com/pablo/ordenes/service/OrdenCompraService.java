package com.pablo.ordenes.service;

import com.pablo.ordenes.dto.OrdenCompraRequest;
import com.pablo.ordenes.dto.OrdenCompraResponse;

import java.util.List;

public interface OrdenCompraService {
    List<OrdenCompraResponse> listar();
    OrdenCompraResponse obtenerPorId(Long id);
    String obtenerEstado(Long id);
    OrdenCompraResponse crear(OrdenCompraRequest request);
    OrdenCompraResponse actualizar(Long id, OrdenCompraRequest request);
    void eliminar(Long id);
}
