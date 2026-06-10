package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.rest;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.CadastrarVeterinarioCommand;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.CriarDisponibilidadeCommand;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioService;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.AcaoStatusVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.DisponibilidadeVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusDisponibilidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.TipoAtendimento;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

@RestController
@Validated
@RequestMapping("/api/v1/veterinarios")
public class VeterinarioController {

    private final VeterinarioService service;

    public VeterinarioController(VeterinarioService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<VeterinarioResponse> cadastrar(@Valid @RequestBody CadastrarVeterinarioRequest request) {
        Veterinario veterinario = service.cadastrar(new CadastrarVeterinarioCommand(
                request.nome(), request.emailProfissional(), request.telefone(),
                request.numeroCrmv(), request.ufCrmv(), request.especialidades(),
                request.lojaPrincipalId()));
        return ResponseEntity.created(URI.create("/api/v1/veterinarios/" + veterinario.id()))
                .body(mapear(veterinario));
    }

    @GetMapping("/{id}")
    VeterinarioResponse buscar(@PathVariable UUID id) {
        return mapear(service.buscar(id));
    }

    @GetMapping
    List<VeterinarioResponse> listar(
            @RequestParam(required = false) UUID lojaId,
            @RequestParam(required = false) String especialidade) {
        return service.listar(lojaId, especialidade).stream().map(this::mapear).toList();
    }

    @PatchMapping("/{id}/status")
    VeterinarioResponse alterarStatus(@PathVariable UUID id,
            @Valid @RequestBody AlterarStatusRequest request) {
        return mapear(service.alterarStatus(id, request.acao()));
    }

    @PostMapping("/{id}/validacoes-conselho")
    VeterinarioResponse validar(@PathVariable UUID id) {
        return mapear(service.validarNoConselho(id));
    }

    @PutMapping("/{id}/especialidades")
    VeterinarioResponse especialidades(@PathVariable UUID id,
            @Valid @RequestBody AtualizarEspecialidadesRequest request) {
        return mapear(service.substituirEspecialidades(id, request.especialidades()));
    }

    @PostMapping("/{id}/disponibilidades")
    ResponseEntity<DisponibilidadeResponse> criarDisponibilidade(@PathVariable UUID id,
            @Valid @RequestBody CriarDisponibilidadeRequest request) {
        var criada = service.criarDisponibilidade(id, new CriarDisponibilidadeCommand(
                request.lojaId(), request.inicio(), request.fim(), request.tipoAtendimento()));
        return ResponseEntity.created(URI.create("/api/v1/veterinarios/" + id
                + "/disponibilidades/" + criada.id())).body(mapear(criada));
    }

    @GetMapping("/{id}/disponibilidades")
    List<DisponibilidadeResponse> disponibilidades(@PathVariable UUID id) {
        return service.listarDisponibilidades(id).stream().map(this::mapear).toList();
    }

    @DeleteMapping("/{id}/disponibilidades/{disponibilidadeId}")
    ResponseEntity<Void> cancelarDisponibilidade(@PathVariable UUID id,
            @PathVariable UUID disponibilidadeId) {
        service.cancelarDisponibilidade(id, disponibilidadeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/disponiveis")
    List<VeterinarioResponse> disponiveis(
            @RequestParam @Pattern(regexp = "\\d{8}", message = "CEP deve conter 8 dígitos") String cep,
            @RequestParam String especialidade,
            @RequestParam Instant inicio,
            @RequestParam Instant fim) {
        return service.listarDisponiveisPorCep(cep, especialidade, inicio, fim).stream()
                .map(this::mapear).toList();
    }

    private VeterinarioResponse mapear(Veterinario veterinario) {
        return new VeterinarioResponse(veterinario.id(), veterinario.nome(),
                veterinario.emailProfissional(), veterinario.telefone(),
                veterinario.crmv().numero(), veterinario.crmv().uf(),
                veterinario.especialidades().stream().map(Especialidade::nome).sorted().toList(),
                veterinario.lojaPrincipalId(), veterinario.statusValidacao(),
                veterinario.validadoEm(), veterinario.ativo(),
                veterinario.criadoEm(), veterinario.atualizadoEm());
    }

    private DisponibilidadeResponse mapear(DisponibilidadeVeterinario disponibilidade) {
        return new DisponibilidadeResponse(disponibilidade.id(), disponibilidade.veterinarioId(),
                disponibilidade.lojaId(), disponibilidade.inicio(), disponibilidade.fim(),
                disponibilidade.tipoAtendimento(), disponibilidade.status());
    }

    public record CadastrarVeterinarioRequest(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email String emailProfissional,
            @NotBlank @Size(max = 30) String telefone,
            @NotBlank @Size(max = 30) String numeroCrmv,
            @NotBlank @Pattern(regexp = "[A-Za-z]{2}") String ufCrmv,
            @NotEmpty Set<@NotBlank String> especialidades,
            @NotNull UUID lojaPrincipalId) {
    }

    public record AlterarStatusRequest(@NotNull AcaoStatusVeterinario acao) {
    }

    public record AtualizarEspecialidadesRequest(
            @NotEmpty Set<@NotBlank String> especialidades) {
    }

    public record CriarDisponibilidadeRequest(
            @NotNull UUID lojaId,
            @NotNull @Future Instant inicio,
            @NotNull @Future Instant fim,
            @NotNull TipoAtendimento tipoAtendimento) {
    }

    public record VeterinarioResponse(
            UUID id,
            String nome,
            String emailProfissional,
            String telefone,
            String numeroCrmv,
            String ufCrmv,
            List<String> especialidades,
            UUID lojaPrincipalId,
            StatusValidacaoProfissional statusValidacao,
            Instant validadoEm,
            boolean ativo,
            Instant criadoEm,
            Instant atualizadoEm) {
    }

    public record DisponibilidadeResponse(
            UUID id,
            UUID veterinarioId,
            UUID lojaId,
            Instant inicio,
            Instant fim,
            TipoAtendimento tipoAtendimento,
            StatusDisponibilidade status) {
    }
}
