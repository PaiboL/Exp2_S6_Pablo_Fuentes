package cl.duoc.biblioteca.base.repository;

import cl.duoc.biblioteca.base.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LibroRepository extends JpaRepository<Libro, Long> {}
