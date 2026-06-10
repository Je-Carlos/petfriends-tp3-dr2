package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import java.util.Locale;

public record Crmv(String numero, String uf) {

    public Crmv {
        numero = numero == null ? "" : numero.trim();
        uf = uf == null ? "" : uf.trim().toUpperCase(Locale.ROOT);
        if (numero.isBlank()) {
            throw new RegraNegocioException("Número do CRMV é obrigatório");
        }
        if (uf.length() != 2) {
            throw new RegraNegocioException("UF do CRMV deve conter 2 caracteres");
        }
    }
}
