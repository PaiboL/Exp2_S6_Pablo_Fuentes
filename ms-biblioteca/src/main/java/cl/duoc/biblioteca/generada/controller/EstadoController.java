package cl.duoc.biblioteca.generada.controller;

import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstadoController {
  private final Environment environment;

  public EstadoController(Environment environment) {
    this.environment = environment;
  }

  @GetMapping("/api/estado")
  public Map<String, String> estado() {
    return Map.of(
        "mensaje",
        "Servicio activo",
        "servicio",
        environment.getRequiredProperty("spring.application.name"));
  }
}
