package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CrmvTest {

    @Test
    void normalizaNumeroEUf() {
        var crmv = new Crmv(" 12345 ", "rj");

        assertThat(crmv.numero()).isEqualTo("12345");
        assertThat(crmv.uf()).isEqualTo("RJ");
    }

    @Test
    void rejeitaNumeroVazio() {
        assertThatThrownBy(() -> new Crmv(" ", "RJ"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Número do CRMV é obrigatório");
    }

    @Test
    void rejeitaUfInvalida() {
        assertThatThrownBy(() -> new Crmv("12345", "RIO"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("UF do CRMV deve conter 2 caracteres");
    }
}
