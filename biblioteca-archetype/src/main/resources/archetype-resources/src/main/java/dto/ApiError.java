#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.dto;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/** Respuesta inmutable. Builder valida y centraliza la construcción del contrato de error. */
public record ApiError(
    Instant timestamp,
    int status,
    String error,
    String mensaje,
    String path,
    Map<String, String> detalles) {
  public ApiError {
    Objects.requireNonNull(timestamp, "timestamp requerido");
    if (status < 400 || status > 599)
      throw new IllegalArgumentException("Estado de error inválido");
    if (error == null
        || error.isBlank()
        || mensaje == null
        || mensaje.isBlank()
        || path == null
        || path.isBlank()) throw new IllegalArgumentException("Error incompleto");
    detalles = Map.copyOf(Objects.requireNonNull(detalles));
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private Instant timestamp = Instant.now();
    private int status;
    private String error;
    private String mensaje;
    private String path;
    private Map<String, String> detalles = Map.of();

    private Builder() {}

    public Builder timestamp(Instant value) {
      timestamp = value;
      return this;
    }

    public Builder status(int value) {
      status = value;
      return this;
    }

    public Builder error(String value) {
      error = value;
      return this;
    }

    public Builder mensaje(String value) {
      mensaje = value;
      return this;
    }

    public Builder path(String value) {
      path = value;
      return this;
    }

    public Builder detalles(Map<String, String> value) {
      detalles = Map.copyOf(value);
      return this;
    }

    public ApiError build() {
      return new ApiError(timestamp, status, error, mensaje, path, detalles);
    }
  }
}
