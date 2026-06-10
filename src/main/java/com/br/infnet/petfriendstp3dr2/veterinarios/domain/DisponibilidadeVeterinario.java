package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class DisponibilidadeVeterinario {

    private final UUID id;
    private final UUID veterinarioId;
    private final UUID lojaId;
    private final Instant inicio;
    private final Instant fim;
    private final TipoAtendimento tipoAtendimento;
    private StatusDisponibilidade status;
    private final Instant criadoEm;
    private Instant atualizadoEm;

    private DisponibilidadeVeterinario(UUID id, UUID veterinarioId, UUID lojaId,
            Instant inicio, Instant fim, TipoAtendimento tipoAtendimento,
            StatusDisponibilidade status, Instant criadoEm, Instant atualizadoEm) {
        this.id = Objects.requireNonNull(id);
        this.veterinarioId = Objects.requireNonNull(veterinarioId);
        this.lojaId = Objects.requireNonNull(lojaId);
        this.inicio = Objects.requireNonNull(inicio);
        this.fim = Objects.requireNonNull(fim);
        this.tipoAtendimento = Objects.requireNonNull(tipoAtendimento);
        this.status = Objects.requireNonNull(status);
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
        if (!fim.isAfter(inicio)) {
            throw new RegraNegocioException("Fim da disponibilidade deve ser posterior ao início");
        }
        if (!inicio.isAfter(criadoEm)) {
            throw new RegraNegocioException("Disponibilidade deve iniciar no futuro");
        }
    }

    public static DisponibilidadeVeterinario nova(UUID id, UUID veterinarioId, UUID lojaId,
            Instant inicio, Instant fim, TipoAtendimento tipoAtendimento, Instant agora) {
        return new DisponibilidadeVeterinario(id, veterinarioId, lojaId, inicio, fim,
                tipoAtendimento, StatusDisponibilidade.ATIVA, agora, agora);
    }

    public static DisponibilidadeVeterinario restaurar(UUID id, UUID veterinarioId, UUID lojaId,
            Instant inicio, Instant fim, TipoAtendimento tipoAtendimento,
            StatusDisponibilidade status, Instant criadoEm, Instant atualizadoEm) {
        return new DisponibilidadeVeterinario(id, veterinarioId, lojaId, inicio, fim,
                tipoAtendimento, status, criadoEm, atualizadoEm);
    }

    public boolean sobrepoe(Instant outroInicio, Instant outroFim) {
        return status == StatusDisponibilidade.ATIVA
                && inicio.isBefore(outroFim)
                && fim.isAfter(outroInicio);
    }

    public boolean cobre(Instant consultaInicio, Instant consultaFim) {
        return status == StatusDisponibilidade.ATIVA
                && !inicio.isAfter(consultaInicio)
                && !fim.isBefore(consultaFim);
    }

    public void cancelar(Instant agora) {
        status = StatusDisponibilidade.CANCELADA;
        atualizadoEm = agora;
    }

    public UUID id() { return id; }
    public UUID veterinarioId() { return veterinarioId; }
    public UUID lojaId() { return lojaId; }
    public Instant inicio() { return inicio; }
    public Instant fim() { return fim; }
    public TipoAtendimento tipoAtendimento() { return tipoAtendimento; }
    public StatusDisponibilidade status() { return status; }
    public Instant criadoEm() { return criadoEm; }
    public Instant atualizadoEm() { return atualizadoEm; }
}
