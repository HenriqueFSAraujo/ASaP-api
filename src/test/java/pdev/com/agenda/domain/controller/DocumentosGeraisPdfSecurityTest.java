package pdev.com.agenda.domain.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import pdev.com.agenda.config.SecurityConfig;
import pdev.com.agenda.config.TokenService;
import pdev.com.agenda.domain.service.DocumentosGeraisPdfService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentosGeraisPdfController.class)
@Import(SecurityConfig.class)
class DocumentosGeraisPdfSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentosGeraisPdfService documentService;

    @MockBean
    private TokenService tokenService;

    @MockBean
    private UserDetailsService userDetailsService;

    @Test
    void deleteEndpointRejectsRequestsWithoutAuthentication() throws Exception {
        mockMvc.perform(delete("/api/documentos-gerais-pdf/1"))
                .andExpect(status().isForbidden());
    }
}
