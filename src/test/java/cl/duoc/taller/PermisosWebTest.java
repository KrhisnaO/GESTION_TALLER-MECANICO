package cl.duoc.taller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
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
class PermisosWebTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void sinSesionRedirigeAlLogin() throws Exception {
        mvc.perform(get("/ordenes"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void indicadoresSoloAdministracion() throws Exception {
        mvc.perform(get("/indicadores").with(user("recepcion").roles("RECEPCION"))).andExpect(status().isForbidden());
        mvc.perform(get("/indicadores").with(user("mecanico1").roles("MECANICO"))).andExpect(status().isForbidden());
        mvc.perform(get("/indicadores").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void mecanicoNoAccedeAClientesNiUsuarios() throws Exception {
        mvc.perform(get("/clientes").with(user("mecanico1").roles("MECANICO"))).andExpect(status().isForbidden());
        mvc.perform(get("/usuarios").with(user("mecanico1").roles("MECANICO"))).andExpect(status().isForbidden());
    }

    @Test
    void tableroResponde() throws Exception {
        mvc.perform(get("/ordenes").with(user("recepcion").roles("RECEPCION"))).andExpect(status().isOk());
        mvc.perform(get("/ordenes").with(user("mecanico1").roles("MECANICO"))).andExpect(status().isOk());
    }

    @Test
    void enlaceInventadoNoMuestraInformacion() throws Exception {
        mvc.perform(get("/seguimiento/enlace-inventado-que-no-existe-123")).andExpect(status().isNotFound());
    }
}
