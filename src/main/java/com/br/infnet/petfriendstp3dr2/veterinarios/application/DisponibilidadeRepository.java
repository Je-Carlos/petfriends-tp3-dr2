package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.DisponibilidadeVeterinario;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DisponibilidadeRepository {
    DisponibilidadeVeterinario salvar(DisponibilidadeVeterinario disponibilidade);
    Optional<DisponibilidadeVeterinario> buscarPorId(UUID id);
    List<DisponibilidadeVeterinario> listarPorVeterinario(UUID veterinarioId);
    List<DisponibilidadeVeterinario> listarAtivas(UUID veterinarioId);
    List<DisponibilidadeVeterinario> listarQueCobrem(UUID lojaId, Instant inicio, Instant fim);
}
