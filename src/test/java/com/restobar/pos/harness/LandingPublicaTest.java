package com.restobar.pos.harness;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Contrato de la portada pública: sin sesión se muestra la landing con acceso a
 * /login y sin datos de negocio; con sesión se mantiene el dashboard de siempre.
 */
@SpringBootTest
@AutoConfigureMockMvc
class LandingPublicaTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void anonimo_veLanding() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("RestoBar POS")))
                .andExpect(content().string(containsString("Iniciar sesión")))
                .andExpect(content().string(containsString("/login")))
                .andExpect(content().string(not(containsString("Resumen del día"))))
                .andExpect(content().string(containsString("lp-header")))
                .andExpect(content().string(containsString("lp-logo")))
                .andExpect(content().string(containsString("lp-footer")));
    }

    @Test
    void autenticado_veDashboard() throws Exception {
        mockMvc.perform(get("/").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Resumen del día")));
    }
}
