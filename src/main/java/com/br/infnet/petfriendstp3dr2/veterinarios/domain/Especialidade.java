package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import java.util.Locale;

public record Especialidade(String nome) {

    public Especialidade {
        nome = nome == null ? "" : nome.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        if (nome.isBlank()) {
            throw new RegraNegocioException("Especialidade é obrigatória");
        }
    }
}
