#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.controller;

import ${package}.dto.ApiError;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
  private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

  private ApiError error(
      HttpStatusCode status, String mensaje, WebRequest request, Map<String, String> detalles) {
    var http = HttpStatus.resolve(status.value());
    String path = ((ServletWebRequest) request).getRequest().getRequestURI();
    return ApiError.builder()
        .status(status.value())
        .error(http == null ? "Error" : http.getReasonPhrase())
        .mensaje(mensaje)
        .path(path)
        .detalles(detalles)
        .build();
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    Map<String, String> campos = new LinkedHashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(
            e ->
                campos.putIfAbsent(
                    e.getField(),
                    e.getDefaultMessage() == null ? "Valor inválido" : e.getDefaultMessage()));
    return new ResponseEntity<>(
        error(status, "Revisa los campos del libro.", request, campos), headers, status);
  }

  @Override
  protected ResponseEntity<Object> handleExceptionInternal(
      Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    String mensaje = "Solicitud inválida. Revisa la ruta, el método y los datos.";
    if (ex instanceof ResponseStatusException response && response.getReason() != null)
      mensaje = response.getReason();
    return new ResponseEntity<>(error(status, mensaje, request, Map.of()), headers, status);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Object> inesperado(Exception ex, WebRequest request) {
    LOG.error("Error inesperado al procesar la solicitud", ex);
    return ResponseEntity.internalServerError()
        .body(
            error(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno. Revisa el registro del servidor.",
                request,
                Map.of()));
  }
}
