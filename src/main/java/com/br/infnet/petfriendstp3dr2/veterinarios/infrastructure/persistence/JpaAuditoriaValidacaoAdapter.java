package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.AuditoriaValidacaoPort;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaAuditoriaValidacaoAdapter implements AuditoriaValidacaoPort {

    private final SpringDataValidacaoRepository repository;

    JpaAuditoriaValidacaoAdapter(SpringDataValidacaoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void registrar(UUID veterinarioId, String status, String mensagem, Instant validadoEm) {
        var entity = new ValidacaoProfissionalJpaEntity();
        entity.id = UUID.randomUUID();
        entity.veterinarioId = veterinarioId;
        entity.status = status;
        entity.mensagem = mensagem;
        entity.validadoEm = validadoEm;
        repository.save(entity);
    }
}
