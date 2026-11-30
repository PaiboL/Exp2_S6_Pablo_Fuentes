#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.service;

import ${package}.dto.LibroRequest;
import ${package}.model.Libro;
import ${package}.repository.LibroRepository;
import java.time.Year;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class LibroService {
  private final LibroRepository repository;

  public LibroService(LibroRepository repository) {
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public List<Libro> listar() {
    return repository.findAll(Sort.by("id"));
  }

  @Transactional(readOnly = true)
  public Libro obtener(Long id) {
    if (id == null || id < 1)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El ID debe ser mayor que cero");
    return repository
        .findById(id)
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
  }

  public Libro crear(LibroRequest request) {
    Libro libro = new Libro();
    asignar(libro, request);
    return repository.save(libro);
  }

  public Libro actualizar(Long id, LibroRequest request) {
    Libro libro = obtener(id);
    asignar(libro, request);
    return repository.save(libro);
  }

  public void eliminar(Long id) {
    repository.delete(obtener(id));
  }

  private void asignar(Libro libro, LibroRequest r) {
    if (r.anioPublicacion() > Year.now().getValue())
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El año no puede ser futuro");
    libro.setTitulo(r.titulo().trim());
    libro.setAutor(r.autor().trim());
    libro.setAnioPublicacion(r.anioPublicacion());
    libro.setGenero(r.genero().trim());
  }
}
