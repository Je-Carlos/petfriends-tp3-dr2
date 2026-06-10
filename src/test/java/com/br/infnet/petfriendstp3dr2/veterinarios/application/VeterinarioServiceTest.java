package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.DisponibilidadeVeterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.RegraNegocioException;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.TipoAtendimento;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VeterinarioServiceTest {

    @Mock VeterinarioRepository veterinarioRepository;
    @Mock DisponibilidadeRepository disponibilidadeRepository;
    @Mock LojaRegionalPort lojaRegionalPort;
    @Mock ValidacaoProfissionalPort validacaoProfissionalPort;
    @Mock EventPublisherPort eventPublisherPort;

    private VeterinarioService service;
    private final UUID lojaId = UUID.randomUUID();
    private final Instant agora = Instant.parse("2026-06-10T10:00:00Z");

    @BeforeEach
    void setUp() {
        service = new VeterinarioService(veterinarioRepository, disponibilidadeRepository,
                lojaRegionalPort, validacaoProfissionalPort, eventPublisherPort,
                Clock.fixed(agora, ZoneOffset.UTC));
    }

    @Test
    void cadastraVeterinarioDepoisDeValidarLojaEUnicidade() {
        when(lojaRegionalPort.existe(lojaId)).thenReturn(true);
        when(veterinarioRepository.existePorCrmv("12345", "RJ")).thenReturn(false);
        when(veterinarioRepository.salvar(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Veterinario criado = service.cadastrar(new CadastrarVeterinarioCommand(
                "Ana Souza", "ana@petfriends.com", "21999999999",
                "12345", "RJ", Set.of("Clínica geral"), lojaId));

        assertThat(criado.lojaPrincipalId()).isEqualTo(lojaId);
        verify(eventPublisherPort).publicar(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void impedeCadastroQuandoLojaNaoExiste() {
        when(lojaRegionalPort.existe(lojaId)).thenReturn(false);

        assertThatThrownBy(() -> service.cadastrar(new CadastrarVeterinarioCommand(
                "Ana Souza", "ana@petfriends.com", "21999999999",
                "12345", "RJ", Set.of("Clínica geral"), lojaId)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Loja principal não encontrada");

        verify(veterinarioRepository, never()).salvar(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void impedeDisponibilidadeSobreposta() {
        UUID veterinarioId = UUID.randomUUID();
        var existente = DisponibilidadeVeterinario.nova(
                UUID.randomUUID(), veterinarioId, lojaId,
                Instant.parse("2026-06-11T10:00:00Z"),
                Instant.parse("2026-06-11T12:00:00Z"),
                TipoAtendimento.PRESENCIAL, agora);
        when(veterinarioRepository.buscarPorId(veterinarioId))
                .thenReturn(Optional.of(veterinario(veterinarioId)));
        when(lojaRegionalPort.existe(lojaId)).thenReturn(true);
        when(disponibilidadeRepository.listarAtivas(veterinarioId)).thenReturn(List.of(existente));

        assertThatThrownBy(() -> service.criarDisponibilidade(
                veterinarioId, new CriarDisponibilidadeCommand(
                        lojaId, Instant.parse("2026-06-11T11:00:00Z"),
                        Instant.parse("2026-06-11T13:00:00Z"), TipoAtendimento.PRESENCIAL)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Disponibilidade sobrepõe um período existente");
    }

    private Veterinario veterinario(UUID id) {
        return Veterinario.novo(id, "Ana", "ana@petfriends.com", "21999999999",
                new com.br.infnet.petfriendstp3dr2.veterinarios.domain.Crmv("12345", "RJ"),
                Set.of(new com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade("Clínica geral")),
                lojaId, agora);
    }
}
