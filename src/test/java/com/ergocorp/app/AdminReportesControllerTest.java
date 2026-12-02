package com.ergocorp.app;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AdminReportesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void adminPuedeAbrirReportesSinErrores() throws Exception {
        mockMvc.perform(get("/admin/reportes")
                        .with(user("admin@ergocorp.com").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("reportes"));
    }
}
