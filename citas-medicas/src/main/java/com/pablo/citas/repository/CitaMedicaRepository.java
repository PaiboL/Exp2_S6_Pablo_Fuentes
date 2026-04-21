package com.pablo.citas.repository;

import com.pablo.citas.entity.CitaMedica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CitaMedicaRepository extends JpaRepository<CitaMedica, Long> {
    List<CitaMedica> findAllByActivoTrueOrderByFechaAscHoraAsc();
    Optional<CitaMedica> findByIdAndActivoTrue(Long id);
    boolean existsByMedicoIgnoreCaseAndFechaAndHoraAndActivoTrue(String medico, LocalDate fecha, String hora);
    List<CitaMedica> findAllByEspecialidadIgnoreCaseAndFechaAndActivoTrueOrderByHoraAsc(String especialidad, LocalDate fecha);
}
