package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.DisponibilidadeRepository;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.DisponibilidadeVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusDisponibilidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.TipoAtendimento;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaDisponibilidadeRepositoryAdapter implements DisponibilidadeRepository {

    private final SpringDataDisponibilidadeRepository repository;

    JpaDisponibilidadeRepositoryAdapter(SpringDataDisponibilidadeRepository repository) {
        this.repository = repository;
    }

    @Override
    public DisponibilidadeVeterinario salvar(DisponibilidadeVeterinario disponibilidade) {
        DisponibilidadeJpaEntity entity = repository.findById(disponibilidade.id())
                .orElseGet(DisponibilidadeJpaEntity::new);
        entity.id = disponibilidade.id();
        entity.veterinarioId = disponibilidade.veterinarioId();
        entity.lojaId = disponibilidade.lojaId();
        entity.inicio = disponibilidade.inicio();
        entity.fim = disponibilidade.fim();
        entity.tipoAtendimento = disponibilidade.tipoAtendimento().name();
        entity.status = disponibilidade.status().name();
        entity.criadoEm = disponibilidade.criadoEm();
        entity.atualizadoEm = disponibilidade.atualizadoEm();
        return mapear(repository.save(entity));
    }

    @Override
    public Optional<DisponibilidadeVeterinario> buscarPorId(UUID id) {
        return repository.findById(id).map(this::mapear);
    }

    @Override
    public List<DisponibilidadeVeterinario> listarPorVeterinario(UUID veterinarioId) {
        return mapear(repository.findByVeterinarioIdOrderByInicio(veterinarioId));
    }

    @Override
    public List<DisponibilidadeVeterinario> listarAtivas(UUID veterinarioId) {
        return mapear(repository.findByVeterinarioIdAndStatus(veterinarioId, "ATIVA"));
    }

    @Override
    public List<DisponibilidadeVeterinario> listarQueCobrem(
            UUID lojaId, Instant inicio, Instant fim) {
        return mapear(repository.findQueCobrem(lojaId, inicio, fim));
    }

    private List<DisponibilidadeVeterinario> mapear(List<DisponibilidadeJpaEntity> entities) {
        return entities.stream().map(this::mapear).toList();
    }

    private DisponibilidadeVeterinario mapear(DisponibilidadeJpaEntity entity) {
        return DisponibilidadeVeterinario.restaurar(entity.id, entity.veterinarioId,
                entity.lojaId, entity.inicio, entity.fim,
                TipoAtendimento.valueOf(entity.tipoAtendimento),
                StatusDisponibilidade.valueOf(entity.status),
                entity.criadoEm, entity.atualizadoEm);
    }
}
