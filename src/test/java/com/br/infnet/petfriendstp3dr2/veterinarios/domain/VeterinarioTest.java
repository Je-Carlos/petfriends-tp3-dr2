package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class VeterinarioTest {

    @Test
    void novoVeterinarioNascePendenteEInativo() {
        var veterinario = novoVeterinario();

        assertThat(veterinario.statusValidacao()).isEqualTo(StatusValidacaoProfissional.PENDENTE);
        assertThat(veterinario.ativo()).isFalse();
    }

    @Test
    void ativacaoExigeValidacaoProfissional() {
        var veterinario = novoVeterinario();

        assertThatThrownBy(() -> veterinario.alterarSituacao(AcaoStatusVeterinario.ATIVAR, Instant.now()))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Veterinário precisa estar validado para ser ativado");
    }

    @Test
    void validacaoPermiteAtivacaoEAptidao() {
        var agora = Instant.parse("2026-06-10T12:00:00Z");
        var veterinario = novoVeterinario();

        veterinario.registrarValidacao(StatusValidacaoProfissional.VALIDADO, agora);
        veterinario.alterarSituacao(AcaoStatusVeterinario.ATIVAR, agora);

        assertThat(veterinario.estaApto()).isTrue();
        assertThat(veterinario.validadoEm()).isEqualTo(agora);
    }

    @Test
    void especialidadesSaoNormalizadasESemDuplicidade() {
        var veterinario = novoVeterinario();

        veterinario.substituirEspecialidades(List.of(
                new Especialidade(" Dermatologia "),
                new Especialidade("dermatologia")));

        assertThat(veterinario.especialidades()).containsExactly(new Especialidade("DERMATOLOGIA"));
    }

    private Veterinario novoVeterinario() {
        return Veterinario.novo(
                UUID.randomUUID(),
                "Ana Souza",
                "ana@petfriends.com",
                "21999999999",
                new Crmv("12345", "RJ"),
                Set.of(new Especialidade("Clínica geral")),
                UUID.randomUUID(),
                Instant.parse("2026-06-10T10:00:00Z"));
    }
}
