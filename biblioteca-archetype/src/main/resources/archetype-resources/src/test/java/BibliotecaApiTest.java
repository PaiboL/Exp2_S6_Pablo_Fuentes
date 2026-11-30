#set( $symbol_pound = '#' )
#set( $symbol_dollar = '$' )
#set( $symbol_escape = '\' )
package ${package};

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
class BibliotecaApiTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  private final String data =
      "{${symbol_escape}"titulo${symbol_escape}":${symbol_escape}"Prueba${symbol_escape}",${symbol_escape}"autor${symbol_escape}":${symbol_escape}"Autor${symbol_escape}",${symbol_escape}"anioPublicacion${symbol_escape}":2020,${symbol_escape}"genero${symbol_escape}":${symbol_escape}"Ensayo${symbol_escape}"}";

  @Test
  void listado() throws Exception {
    mvc.perform(get("/api/libros"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("${symbol_dollar}", hasSize(3)))
        .andExpect(jsonPath("${symbol_dollar}[0].anioPublicacion").value(1967));
  }

  @Test
  void detalle() throws Exception {
    mvc.perform(get("/api/libros/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("${symbol_dollar}.titulo").value("Cien años de soledad"));
  }

  @Test
  void cicloCompleto() throws Exception {
    var res =
        mvc.perform(post("/api/libros").contentType("application/json").content(data))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andReturn();
    long id = mapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    mvc.perform(get("/api/libros/" + id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("${symbol_dollar}.autor").value("Autor"));
    mvc.perform(
            put("/api/libros/" + id)
                .contentType("application/json")
                .content(data.replace("Prueba", "Editado")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("${symbol_dollar}.titulo").value("Editado"));
    mvc.perform(get("/api/libros/" + id)).andExpect(jsonPath("${symbol_dollar}.titulo").value("Editado"));
    mvc.perform(delete("/api/libros/" + id)).andExpect(status().isNoContent());
    mvc.perform(get("/api/libros/" + id)).andExpect(status().isNotFound());
  }

  @Test
  void tituloVacio() throws Exception {
    mvc.perform(
            post("/api/libros")
                .contentType("application/json")
                .content(data.replace("Prueba", "   ")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void anioFuturo() throws Exception {
    mvc.perform(
            post("/api/libros")
                .contentType("application/json")
                .content(data.replace("2020", "9999")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void actualizarInexistente() throws Exception {
    mvc.perform(put("/api/libros/99999").contentType("application/json").content(data))
        .andExpect(status().isNotFound());
  }

  @Test
  void eliminarInexistente() throws Exception {
    mvc.perform(delete("/api/libros/99999")).andExpect(status().isNotFound());
  }

  @Test
  void idInvalido() throws Exception {
    mvc.perform(get("/api/libros/abc")).andExpect(status().isBadRequest());
  }
}
