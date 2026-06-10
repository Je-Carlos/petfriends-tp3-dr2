package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class Veterinario {

    private final UUID id;
    private String nome;
    private String emailProfissional;
    private String telefone;
    private final Crmv crmv;
    private Set<Especialidade> especialidades;
    private final UUID lojaPrincipalId;
    private StatusValidacaoProfissional statusValidacao;
    private Instant validadoEm;
    private boolean ativo;
    private final Instant criadoEm;
    private Instant atualizadoEm;

    private Veterinario(UUID id, String nome, String emailProfissional, String telefone,
            Crmv crmv, Collection<Especialidade> especialidades, UUID lojaPrincipalId,
            StatusValidacaoProfissional statusValidacao, Instant validadoEm, boolean ativo,
            Instant criadoEm, Instant atualizadoEm) {
        this.id = Objects.requireNonNull(id);
        this.nome = obrigatorio(nome, "Nome é obrigatório");
        this.emailProfissional = obrigatorio(emailProfissional, "E-mail profissional é obrigatório");
        this.telefone = obrigatorio(telefone, "Telefone é obrigatório");
        this.crmv = Objects.requireNonNull(crmv);
        this.lojaPrincipalId = Objects.requireNonNull(lojaPrincipalId);
        this.statusValidacao = Objects.requireNonNull(statusValidacao);
        this.validadoEm = validadoEm;
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.atualizadoEm = Objects.requireNonNull(atualizadoEm);
        substituirEspecialidades(especialidades);
    }

    public static Veterinario novo(UUID id, String nome, String emailProfissional, String telefone,
            Crmv crmv, Collection<Especialidade> especialidades, UUID lojaPrincipalId, Instant agora) {
        return new Veterinario(id, nome, emailProfissional, telefone, crmv, especialidades,
                lojaPrincipalId, StatusValidacaoProfissional.PENDENTE, null, false, agora, agora);
    }

    public static Veterinario restaurar(UUID id, String nome, String emailProfissional, String telefone,
            Crmv crmv, Collection<Especialidade> especialidades, UUID lojaPrincipalId,
            StatusValidacaoProfissional statusValidacao, Instant validadoEm, boolean ativo,
            Instant criadoEm, Instant atualizadoEm) {
        return new Veterinario(id, nome, emailProfissional, telefone, crmv, especialidades,
                lojaPrincipalId, statusValidacao, validadoEm, ativo, criadoEm, atualizadoEm);
    }

    public void registrarValidacao(StatusValidacaoProfissional status, Instant agora) {
        if (status == StatusValidacaoProfissional.PENDENTE) {
            throw new RegraNegocioException("Resultado da validação não pode ser pendente");
        }
        statusValidacao = status;
        validadoEm = agora;
        if (status != StatusValidacaoProfissional.VALIDADO) {
            ativo = false;
        }
        atualizadoEm = agora;
    }

    public void alterarSituacao(AcaoStatusVeterinario acao, Instant agora) {
        switch (acao) {
            case ATIVAR -> {
                if (statusValidacao != StatusValidacaoProfissional.VALIDADO) {
                    throw new RegraNegocioException("Veterinário precisa estar validado para ser ativado");
                }
                ativo = true;
            }
            case DESATIVAR -> ativo = false;
            case SUSPENDER -> {
                ativo = false;
                statusValidacao = StatusValidacaoProfissional.SUSPENSO;
            }
            case MARCAR_EXPIRADO -> {
                ativo = false;
                statusValidacao = StatusValidacaoProfissional.EXPIRADO;
            }
        }
        atualizadoEm = agora;
    }

    public void substituirEspecialidades(Collection<Especialidade> novas) {
        if (novas == null || novas.isEmpty()) {
            throw new RegraNegocioException("Ao menos uma especialidade é obrigatória");
        }
        this.especialidades = Set.copyOf(new LinkedHashSet<>(novas));
    }

    public boolean estaApto() {
        return ativo && statusValidacao == StatusValidacaoProfissional.VALIDADO;
    }

    private static String obrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new RegraNegocioException(mensagem);
        }
        return valor.trim();
    }

    public UUID id() { return id; }
    public String nome() { return nome; }
    public String emailProfissional() { return emailProfissional; }
    public String telefone() { return telefone; }
    public Crmv crmv() { return crmv; }
    public Set<Especialidade> especialidades() { return especialidades; }
    public UUID lojaPrincipalId() { return lojaPrincipalId; }
    public StatusValidacaoProfissional statusValidacao() { return statusValidacao; }
    public Instant validadoEm() { return validadoEm; }
    public boolean ativo() { return ativo; }
    public Instant criadoEm() { return criadoEm; }
    public Instant atualizadoEm() { return atualizadoEm; }
}
