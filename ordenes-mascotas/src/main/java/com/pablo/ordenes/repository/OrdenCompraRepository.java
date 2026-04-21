package com.pablo.ordenes.repository;

import com.pablo.ordenes.entity.OrdenCompra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrdenCompraRepository extends JpaRepository<OrdenCompra, Long> {
    List<OrdenCompra> findAllByActivoTrueOrderByIdAsc();
    Optional<OrdenCompra> findByIdAndActivoTrue(Long id);
    List<OrdenCompra> findAllByEstadoIgnoreCaseAndActivoTrueOrderByIdAsc(String estado);
}
