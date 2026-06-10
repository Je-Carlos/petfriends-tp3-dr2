package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import java.time.Instant;
import java.util.UUID;

public interface AuditoriaValidacaoPort {
    void registrar(UUID veterinarioId, String status, String mensagem, Instant validadoEm);
}
