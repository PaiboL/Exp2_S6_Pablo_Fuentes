#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.dto;

import jakarta.validation.constraints.*;

public record LibroRequest(
    @NotBlank @Size(max = 200) String titulo,
    @NotBlank @Size(max = 120) String autor,
    @NotNull @Min(1) Integer anioPublicacion,
    @NotBlank @Size(max = 80) String genero) {}
