package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "disponibilidades_veterinario")
class DisponibilidadeJpaEntity {

    @Id UUID id;
    @Column(name = "veterinario_id") UUID veterinarioId;
    @Column(name = "loja_id") UUID lojaId;
    Instant inicio;
    Instant fim;
    @Column(name = "tipo_atendimento") String tipoAtendimento;
    String status;
    @Column(name = "criado_em") Instant criadoEm;
    @Column(name = "atualizado_em") Instant atualizadoEm;
    @Version long version;
}
