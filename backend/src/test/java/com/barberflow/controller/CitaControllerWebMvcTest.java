package com.barberflow.controller;

import com.barberflow.domain.entity.Usuario;
import com.barberflow.domain.enums.Rol;
import com.barberflow.dto.request.CrearCitaRequest;
import com.barberflow.security.JwtAuthenticationFilter;
import com.barberflow.security.JwtTokenProvider;
import com.barberflow.security.SecurityConfig;
import com.barberflow.service.AuthService;
import com.barberflow.service.CitaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = CitaController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthenticationFilter.class, JwtTokenProvider.class}
        )
)
@AutoConfigureMockMvc(addFilters = false)
class CitaControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CitaService citaService;

    @MockBean
    private AuthService authService;

    @Test
    @WithMockUser(username = "admin@barberflow.com", roles = {"ADMINISTRADOR"})
    @DisplayName("WebMvc 1: GET /api/citas responde 200 OK y estructura JSON")
    void testGetCitasRespondeOk() throws Exception {
        Usuario admin = new Usuario("Admin", "admin@barberflow.com", "hash", Rol.ADMINISTRADOR, null);
        when(authService.obtenerUsuarioPorEmail("admin@barberflow.com")).thenReturn(admin);
        when(citaService.getCitas(any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @WithMockUser(username = "admin@barberflow.com", roles = {"ADMINISTRADOR"})
    @DisplayName("WebMvc 2: POST /api/citas con cuerpo inválido responde 400 Bad Request")
    void testCrearCitaInvalidaRespondeBadRequest() throws Exception {
        CrearCitaRequest reqInvalido = new CrearCitaRequest();

        mockMvc.perform(post("/api/citas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqInvalido)))
                .andExpect(status().isBadRequest());
    }
}
