#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package}.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "libro_seq")
  @SequenceGenerator(
      name = "libro_seq",
      sequenceName = "libro_seq",
      allocationSize = 1,
      initialValue = 100)
  private Long id;

  @Column(nullable = false, length = 200)
  private String titulo;

  @Column(nullable = false, length = 120)
  private String autor;

  @Column(name = "anio_publicacion", nullable = false)
  private Integer anioPublicacion;

  @Column(nullable = false, length = 80)
  private String genero;

  public Long getId() {
    return id;
  }

  public String getTitulo() {
    return titulo;
  }

  public void setTitulo(String v) {
    titulo = v;
  }

  public String getAutor() {
    return autor;
  }

  public void setAutor(String v) {
    autor = v;
  }

  public Integer getAnioPublicacion() {
    return anioPublicacion;
  }

  public void setAnioPublicacion(Integer v) {
    anioPublicacion = v;
  }

  public String getGenero() {
    return genero;
  }

  public void setGenero(String v) {
    genero = v;
  }
}
