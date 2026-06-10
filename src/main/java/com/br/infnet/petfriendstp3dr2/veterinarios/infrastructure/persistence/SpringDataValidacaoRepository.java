package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataValidacaoRepository
        extends JpaRepository<ValidacaoProfissionalJpaEntity, UUID> {
}
