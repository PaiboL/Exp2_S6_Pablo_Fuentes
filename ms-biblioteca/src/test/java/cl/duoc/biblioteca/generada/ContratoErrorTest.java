package cl.duoc.biblioteca.generada;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class ContratoErrorTest {
  @Autowired MockMvc mvc;

  @Test
  void noEncontradoUsaBuilderYEstadoHttp() throws Exception {
    mvc.perform(get("/api/libros/99999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.mensaje").value("Libro no encontrado"))
        .andExpect(jsonPath("$.path").value("/api/libros/99999"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void validacionIncluyeCampos() throws Exception {
    mvc.perform(post("/api/libros").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.detalles.titulo").exists())
        .andExpect(jsonPath("$.detalles.anioPublicacion").exists());
  }

  @Test
  void metodoIncorrectoConserva405() throws Exception {
    mvc.perform(patch("/api/libros/1"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.status").value(405));
  }

  @Test
  void anioDecimalEsInvalido() throws Exception {
    mvc.perform(
            post("/api/libros")
                .contentType("application/json")
                .content(
                    "{\"titulo\":\"T\",\"autor\":\"A\",\"anioPublicacion\":2020.5,\"genero\":\"G\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void idCeroEsInvalido() throws Exception {
    mvc.perform(get("/api/libros/0")).andExpect(status().isBadRequest());
  }
}
