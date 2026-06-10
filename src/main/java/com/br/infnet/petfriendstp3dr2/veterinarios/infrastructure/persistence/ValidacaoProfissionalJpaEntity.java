package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "validacoes_profissionais")
class ValidacaoProfissionalJpaEntity {

    @Id UUID id;
    @Column(name = "veterinario_id") UUID veterinarioId;
    String status;
    String mensagem;
    @Column(name = "validado_em") Instant validadoEm;
}
