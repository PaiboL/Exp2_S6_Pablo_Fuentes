#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package};

import static org.junit.jupiter.api.Assertions.*;

import ${package}.dto.ApiError;
import java.time.Instant;
import java.util.HashMap;
import org.junit.jupiter.api.Test;

class ApiErrorBuilderTest {
  private ApiError.Builder valido() {
    return ApiError.builder()
        .status(404)
        .error("Not Found")
        .mensaje("Libro no encontrado")
        .path("/api/libros/9");
  }

  @Test
  void construyeContratoCompleto() {
    var now = Instant.parse("2026-01-01T00:00:00Z");
    var e = valido().timestamp(now).build();
    assertEquals(404, e.status());
    assertEquals(now, e.timestamp());
    assertEquals("/api/libros/9", e.path());
    assertTrue(e.detalles().isEmpty());
  }

  @Test
  void rechazaEstadoExitoso() {
    assertThrows(IllegalArgumentException.class, () -> valido().status(200).build());
  }

  @Test
  void rechazaCamposAusentes() {
    assertThrows(IllegalArgumentException.class, () -> ApiError.builder().status(400).build());
  }

  @Test
  void noComparteMapaMutable() {
    var mapa = new HashMap<String, String>();
    mapa.put("titulo", "obligatorio");
    var b = valido().detalles(mapa);
    mapa.clear();
    var e = b.build();
    assertEquals("obligatorio", e.detalles().get("titulo"));
    assertThrows(UnsupportedOperationException.class, () -> e.detalles().clear());
  }

  @Test
  void construccionesIndependientes() {
    var b = valido();
    var primero = b.build();
    var segundo = b.mensaje("Otro mensaje").build();
    assertEquals("Libro no encontrado", primero.mensaje());
    assertEquals("Otro mensaje", segundo.mensaje());
  }
}
