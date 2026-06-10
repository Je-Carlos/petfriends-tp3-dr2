package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataDisponibilidadeRepository
        extends JpaRepository<DisponibilidadeJpaEntity, UUID> {

    List<DisponibilidadeJpaEntity> findByVeterinarioIdOrderByInicio(UUID veterinarioId);

    List<DisponibilidadeJpaEntity> findByVeterinarioIdAndStatus(UUID veterinarioId, String status);

    @Query("""
            select d from DisponibilidadeJpaEntity d
            where d.lojaId = :lojaId and d.status = 'ATIVA'
              and d.inicio <= :inicio and d.fim >= :fim
            """)
    List<DisponibilidadeJpaEntity> findQueCobrem(
            @Param("lojaId") UUID lojaId,
            @Param("inicio") Instant inicio,
            @Param("fim") Instant fim);
}
