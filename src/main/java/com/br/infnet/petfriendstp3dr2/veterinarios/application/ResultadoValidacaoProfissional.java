package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;

public record ResultadoValidacaoProfissional(
        StatusValidacaoProfissional status,
        String mensagem) {
}
