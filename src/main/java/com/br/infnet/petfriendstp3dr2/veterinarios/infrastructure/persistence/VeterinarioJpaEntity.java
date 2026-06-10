package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "veterinarios")
class VeterinarioJpaEntity {

    @Id UUID id;
    String nome;
    @Column(name = "email_profissional") String emailProfissional;
    String telefone;
    @Column(name = "crmv_numero") String crmvNumero;
    @Column(name = "crmv_uf") String crmvUf;
    @Column(name = "loja_principal_id") UUID lojaPrincipalId;
    @Column(name = "status_validacao") String statusValidacao;
    @Column(name = "validado_em") Instant validadoEm;
    boolean ativo;
    @Column(name = "criado_em") Instant criadoEm;
    @Column(name = "atualizado_em") Instant atualizadoEm;
    @Version long version;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "veterinario_especialidades",
            joinColumns = @JoinColumn(name = "veterinario_id"))
    @Column(name = "especialidade")
    Set<String> especialidades = new LinkedHashSet<>();
}
