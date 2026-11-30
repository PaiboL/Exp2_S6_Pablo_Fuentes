package cl.duoc.biblioteca.generada.repository;

import cl.duoc.biblioteca.generada.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {}
