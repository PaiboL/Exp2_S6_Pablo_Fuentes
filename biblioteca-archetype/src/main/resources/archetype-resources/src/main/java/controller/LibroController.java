#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.controller;

import ${package}.dto.LibroRequest;
import ${package}.model.Libro;
import ${package}.service.LibroService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/libros")
public class LibroController {
  private final LibroService service;

  public LibroController(LibroService service) {
    this.service = service;
  }

  @GetMapping
  public List<Libro> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public Libro obtener(@PathVariable Long id) {
    return service.obtener(id);
  }

  @PostMapping
  public ResponseEntity<Libro> crear(@Valid @RequestBody LibroRequest request) {
    Libro libro = service.crear(request);
    return ResponseEntity.created(URI.create("/api/libros/" + libro.getId())).body(libro);
  }

  @PutMapping("/{id}")
  public Libro actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
    return service.actualizar(id, request);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable Long id) {
    service.eliminar(id);
    return ResponseEntity.noContent().build();
  }
}
