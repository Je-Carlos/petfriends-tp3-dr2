package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.TipoAtendimento;
import java.time.Instant;
import java.util.UUID;

public record CriarDisponibilidadeCommand(
        UUID lojaId,
        Instant inicio,
        Instant fim,
        TipoAtendimento tipoAtendimento) {
}
