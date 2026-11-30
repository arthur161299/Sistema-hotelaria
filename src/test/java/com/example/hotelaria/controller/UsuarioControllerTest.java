package com.example.hotelaria.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.hotelaria.dto.UsuarioDTO;
import com.example.hotelaria.model.Perfil;
import com.example.hotelaria.service.UsuarioService;

@WebMvcTest(UsuarioController.class)
@WithMockUser
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    void cadastrarDeveRetornar201SemExporSenha() throws Exception {
        UsuarioDTO salvo = new UsuarioDTO(1L, "Carlos", "carlos@hotel.com", null, Perfil.FUNCIONARIO, true);
        when(usuarioService.cadastrar(any(UsuarioDTO.class))).thenReturn(salvo);

        String json = """
                {"nome":"Carlos","email":"carlos@hotel.com","senha":"123456","perfil":"FUNCIONARIO"}
                """;

        mockMvc.perform(post("/api/usuarios")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("carlos@hotel.com"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void cadastrarSemPerfilDeveRetornar400() throws Exception {
        String json = """
                {"nome":"Carlos","email":"carlos@hotel.com","senha":"123456"}
                """;

        mockMvc.perform(post("/api/usuarios")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarPorPerfilDeveRetornarLista() throws Exception {
        when(usuarioService.listarPorPerfil(Perfil.ADMIN))
                .thenReturn(List.of(new UsuarioDTO(2L, "Bia", "bia@hotel.com", null, Perfil.ADMIN, true)));

        mockMvc.perform(get("/api/usuarios").param("perfil", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].perfil").value("ADMIN"));
    }

    @Test
    void alterarStatusDeveRetornar200() throws Exception {
        when(usuarioService.alterarStatus(1L, false))
                .thenReturn(new UsuarioDTO(1L, "Carlos", "carlos@hotel.com", null, Perfil.FUNCIONARIO, false));

        mockMvc.perform(patch("/api/usuarios/1/status")
                .with(csrf())
                .param("ativo", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));
    }
}