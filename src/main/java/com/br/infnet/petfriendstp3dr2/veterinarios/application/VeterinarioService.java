package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.AcaoStatusVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Crmv;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.DisponibilidadeVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.RegraNegocioException;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VeterinarioService {

    private final VeterinarioRepository veterinarios;
    private final DisponibilidadeRepository disponibilidades;
    private final LojaRegionalPort lojas;
    private final ValidacaoProfissionalPort validacao;
    private final EventPublisherPort eventos;
    private final AuditoriaValidacaoPort auditoria;
    private final Clock clock;

    public VeterinarioService(VeterinarioRepository veterinarios,
            DisponibilidadeRepository disponibilidades, LojaRegionalPort lojas,
            ValidacaoProfissionalPort validacao, EventPublisherPort eventos, Clock clock) {
        this(veterinarios, disponibilidades, lojas, validacao, eventos,
                (id, status, mensagem, validadoEm) -> { }, clock);
    }

    @Autowired
    public VeterinarioService(VeterinarioRepository veterinarios,
            DisponibilidadeRepository disponibilidades, LojaRegionalPort lojas,
            ValidacaoProfissionalPort validacao, EventPublisherPort eventos,
            AuditoriaValidacaoPort auditoria, Clock clock) {
        this.veterinarios = veterinarios;
        this.disponibilidades = disponibilidades;
        this.lojas = lojas;
        this.validacao = validacao;
        this.eventos = eventos;
        this.auditoria = auditoria;
        this.clock = clock;
    }

    public Veterinario cadastrar(CadastrarVeterinarioCommand command) {
        if (!lojas.existe(command.lojaPrincipalId())) {
            throw new RegraNegocioException("Loja principal não encontrada");
        }
        Crmv crmv = new Crmv(command.numeroCrmv(), command.ufCrmv());
        if (veterinarios.existePorCrmv(crmv.numero(), crmv.uf())) {
            throw new RegraNegocioException("CRMV já cadastrado");
        }
        Instant agora = clock.instant();
        Veterinario veterinario = Veterinario.novo(UUID.randomUUID(), command.nome(),
                command.emailProfissional(), command.telefone(), crmv,
                especialidades(command.especialidades()), command.lojaPrincipalId(), agora);
        Veterinario salvo = veterinarios.salvar(veterinario);
        publicar("VeterinarioCadastrado", salvo.id(), agora);
        return salvo;
    }

    @Transactional(readOnly = true)
    public Veterinario buscar(UUID id) {
        return veterinarios.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veterinário não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Veterinario> listar(UUID lojaId, String especialidade) {
        return veterinarios.listar(lojaId,
                especialidade == null || especialidade.isBlank()
                        ? null : new Especialidade(especialidade).nome());
    }

    public Veterinario alterarStatus(UUID id, AcaoStatusVeterinario acao) {
        Veterinario veterinario = buscar(id);
        veterinario.alterarSituacao(acao, clock.instant());
        return veterinarios.salvar(veterinario);
    }

    public Veterinario substituirEspecialidades(UUID id, Collection<String> nomes) {
        Veterinario veterinario = buscar(id);
        veterinario.substituirEspecialidades(especialidades(nomes));
        return veterinarios.salvar(veterinario);
    }

    public Veterinario validarNoConselho(UUID id) {
        Veterinario veterinario = buscar(id);
        Instant agora = clock.instant();
        ResultadoValidacaoProfissional resultado;
        try {
            resultado = validacao.validar(veterinario.crmv().numero(), veterinario.crmv().uf());
        } catch (IntegracaoIndisponivelException exception) {
            auditoria.registrar(id, "INDISPONIVEL", exception.getMessage(), agora);
            throw exception;
        }
        veterinario.registrarValidacao(resultado.status(), agora);
        auditoria.registrar(id, resultado.status().name(), resultado.mensagem(), agora);
        Veterinario salvo = veterinarios.salvar(veterinario);
        publicar(resultado.status() == com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional.VALIDADO
                ? "VeterinarioValidado" : "VeterinarioRejeitado", id, agora);
        return salvo;
    }

    public DisponibilidadeVeterinario criarDisponibilidade(UUID veterinarioId,
            CriarDisponibilidadeCommand command) {
        buscar(veterinarioId);
        if (!lojas.existe(command.lojaId())) {
            throw new RegraNegocioException("Loja não encontrada");
        }
        boolean sobreposta = disponibilidades.listarAtivas(veterinarioId).stream()
                .filter(item -> item.lojaId().equals(command.lojaId()))
                .anyMatch(item -> item.sobrepoe(command.inicio(), command.fim()));
        if (sobreposta) {
            throw new RegraNegocioException("Disponibilidade sobrepõe um período existente");
        }
        Instant agora = clock.instant();
        var disponibilidade = DisponibilidadeVeterinario.nova(UUID.randomUUID(), veterinarioId,
                command.lojaId(), command.inicio(), command.fim(), command.tipoAtendimento(), agora);
        var salva = disponibilidades.salvar(disponibilidade);
        publicar("DisponibilidadeVeterinarioAtualizada", veterinarioId, agora);
        return salva;
    }

    @Transactional(readOnly = true)
    public List<DisponibilidadeVeterinario> listarDisponibilidades(UUID veterinarioId) {
        buscar(veterinarioId);
        return disponibilidades.listarPorVeterinario(veterinarioId);
    }

    public void cancelarDisponibilidade(UUID veterinarioId, UUID disponibilidadeId) {
        buscar(veterinarioId);
        var disponibilidade = disponibilidades.buscarPorId(disponibilidadeId)
                .filter(item -> item.veterinarioId().equals(veterinarioId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disponibilidade não encontrada"));
        disponibilidade.cancelar(clock.instant());
        disponibilidades.salvar(disponibilidade);
    }

    @Transactional(readOnly = true)
    public List<Veterinario> listarDisponiveisPorCep(String cep, String especialidade,
            Instant inicio, Instant fim) {
        return listarDisponiveis(lojas.buscarLojaPorCep(cep), especialidade, inicio, fim);
    }

    @Transactional(readOnly = true)
    public List<Veterinario> listarDisponiveis(UUID lojaId, String especialidade,
            Instant inicio, Instant fim) {
        Set<UUID> ids = disponibilidades.listarQueCobrem(lojaId, inicio, fim).stream()
                .map(DisponibilidadeVeterinario::veterinarioId)
                .collect(Collectors.toSet());
        return listar(lojaId, especialidade).stream()
                .filter(Veterinario::estaApto)
                .filter(item -> ids.contains(item.id()))
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean validarAptidao(UUID veterinarioId, Instant dataHora) {
        Veterinario veterinario = buscar(veterinarioId);
        return veterinario.estaApto() && disponibilidades.listarAtivas(veterinarioId).stream()
                .anyMatch(item -> item.cobre(dataHora, dataHora.plusSeconds(1)));
    }

    private Set<Especialidade> especialidades(Collection<String> nomes) {
        if (nomes == null) {
            throw new RegraNegocioException("Ao menos uma especialidade é obrigatória");
        }
        return nomes.stream().map(Especialidade::new).collect(Collectors.toSet());
    }

    private void publicar(String tipo, UUID id, Instant agora) {
        eventos.publicar(new EventoDominio(UUID.randomUUID(), tipo, id, agora));
    }
}
