package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VeterinarioController.class)
class VeterinarioControllerTest {

    @Autowired MockMvc mockMvc;
    @MockitoBean VeterinarioService service;

    @Test
    void retornaProblemDetailParaCadastroInvalido() throws Exception {
        mockMvc.perform(post("/api/v1/veterinarios")
                        .contentType("application/json")
                        .content("""
                                {
                                  "nome": "",
                                  "emailProfissional": "invalido",
                                  "telefone": "",
                                  "numeroCrmv": "",
                                  "ufCrmv": "RIO",
                                  "especialidades": [],
                                  "lojaPrincipalId": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.violations").isArray());
    }
}
