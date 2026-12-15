package cl.duoc.taller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"dev", "test"})
class ApiConsultaTest {

    private static final String CLAVE = "Taller2026";

    @Autowired
    private MockMvc mvc;

    @Test
    void sinCredencialesResponde401() throws Exception {
        mvc.perform(get("/api/ordenes")).andExpect(status().isUnauthorized());
    }

    @Test
    void soloAdministracionConsulta() throws Exception {
        mvc.perform(get("/api/ordenes").with(httpBasic("recepcion", CLAVE))).andExpect(status().isForbidden());
        mvc.perform(get("/api/ordenes").with(httpBasic("mecanico1", CLAVE))).andExpect(status().isForbidden());
    }

    @Test
    void baseDeDatosRespondeConRegistros() throws Exception {
        mvc.perform(get("/api/base-datos").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motor").value("H2"))
                .andExpect(jsonPath("$.registros.roles").value(3))
                .andExpect(jsonPath("$.registros.usuarios").value(4));
    }

    @Test
    void consultasDevuelvenDatosDeDemostracion() throws Exception {
        mvc.perform(get("/api/clientes").param("q", "11111111-1").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("María José Pérez Lagos"));
        mvc.perform(get("/api/clientes").param("q", "rivas").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rut").value("22222222-2"));
        mvc.perform(get("/api/clientes").param("q", "abcd").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rut").value("11111111-1"));
        mvc.perform(get("/api/inventario").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty());
        mvc.perform(get("/api/ordenes").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test
    void ordenInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/ordenes/999999").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.estado").value(404));
    }

    @Test
    void indicadoresSinFechasResponde400() throws Exception {
        mvc.perform(get("/api/indicadores").with(httpBasic("admin", CLAVE)))
                .andExpect(status().isBadRequest());
    }
}
