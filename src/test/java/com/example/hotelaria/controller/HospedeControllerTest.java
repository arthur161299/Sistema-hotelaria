package com.example.hotelaria.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.example.hotelaria.dto.HospedeDTO;
import com.example.hotelaria.service.HospedeService;

@WebMvcTest(HospedeController.class)
@WithMockUser
class HospedeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HospedeService hospedeService;

    @Test
    void cadastrarDeveRetornar201() throws Exception {
        HospedeDTO salvo = new HospedeDTO(1L, "Ana", "52998224725", "ana@hotel.com", "81999990000");
        when(hospedeService.cadastrar(any(HospedeDTO.class))).thenReturn(salvo);

        String json = """
                {"nome":"Ana","cpf":"52998224725","email":"ana@hotel.com","telefone":"81999990000"}
                """;

        mockMvc.perform(post("/api/hospedes")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Ana"));
    }

    @Test
    void cadastrarSemNomeDeveRetornar400() throws Exception {
        String json = """
                {"cpf":"52998224725","email":"ana@hotel.com","telefone":"81999990000"}
                """;

        mockMvc.perform(post("/api/hospedes")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarPorIdInexistenteDeveRetornar404() throws Exception {
        when(hospedeService.buscarPorId(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Hóspede não encontrado"));

        mockMvc.perform(get("/api/hospedes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirDeveRetornar204() throws Exception {
        mockMvc.perform(delete("/api/hospedes/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}