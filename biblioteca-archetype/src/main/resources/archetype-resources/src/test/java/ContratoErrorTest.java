#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package};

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
        .andExpect(jsonPath("${symbol_dollar}.status").value(404))
        .andExpect(jsonPath("${symbol_dollar}.mensaje").value("Libro no encontrado"))
        .andExpect(jsonPath("${symbol_dollar}.path").value("/api/libros/99999"))
        .andExpect(jsonPath("${symbol_dollar}.timestamp").exists());
  }

  @Test
  void validacionIncluyeCampos() throws Exception {
    mvc.perform(post("/api/libros").contentType("application/json").content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("${symbol_dollar}.status").value(400))
        .andExpect(jsonPath("${symbol_dollar}.detalles.titulo").exists())
        .andExpect(jsonPath("${symbol_dollar}.detalles.anioPublicacion").exists());
  }

  @Test
  void metodoIncorrectoConserva405() throws Exception {
    mvc.perform(patch("/api/libros/1"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("${symbol_dollar}.status").value(405));
  }

  @Test
  void anioDecimalEsInvalido() throws Exception {
    mvc.perform(
            post("/api/libros")
                .contentType("application/json")
                .content(
                    "{${symbol_escape}"titulo${symbol_escape}":${symbol_escape}"T${symbol_escape}",${symbol_escape}"autor${symbol_escape}":${symbol_escape}"A${symbol_escape}",${symbol_escape}"anioPublicacion${symbol_escape}":2020.5,${symbol_escape}"genero${symbol_escape}":${symbol_escape}"G${symbol_escape}"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("${symbol_dollar}.status").value(400));
  }

  @Test
  void idCeroEsInvalido() throws Exception {
    mvc.perform(get("/api/libros/0")).andExpect(status().isBadRequest());
  }
}
