package com.br.infnet.petfriendstp3dr2.veterinarios.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DisponibilidadeVeterinarioTest {

    @Test
    void rejeitaIntervaloSemDuracaoPositiva() {
        var instante = Instant.parse("2026-06-11T10:00:00Z");

        assertThatThrownBy(() -> DisponibilidadeVeterinario.nova(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                instante, instante, TipoAtendimento.PRESENCIAL, instante.minusSeconds(60)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Fim da disponibilidade deve ser posterior ao início");
    }

    @Test
    void identificaSobreposicaoDeIntervalosAtivos() {
        var disponibilidade = disponibilidade(
                "2026-06-11T10:00:00Z", "2026-06-11T12:00:00Z");

        assertThat(disponibilidade.sobrepoe(
                Instant.parse("2026-06-11T11:00:00Z"),
                Instant.parse("2026-06-11T13:00:00Z"))).isTrue();
        assertThat(disponibilidade.sobrepoe(
                Instant.parse("2026-06-11T12:00:00Z"),
                Instant.parse("2026-06-11T13:00:00Z"))).isFalse();
    }

    @Test
    void cancelamentoPreservaRegistroMasRemoveSobreposicao() {
        var disponibilidade = disponibilidade(
                "2026-06-11T10:00:00Z", "2026-06-11T12:00:00Z");

        disponibilidade.cancelar(Instant.parse("2026-06-10T15:00:00Z"));

        assertThat(disponibilidade.status()).isEqualTo(StatusDisponibilidade.CANCELADA);
        assertThat(disponibilidade.sobrepoe(
                Instant.parse("2026-06-11T11:00:00Z"),
                Instant.parse("2026-06-11T13:00:00Z"))).isFalse();
    }

    private DisponibilidadeVeterinario disponibilidade(String inicio, String fim) {
        return DisponibilidadeVeterinario.nova(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Instant.parse(inicio), Instant.parse(fim), TipoAtendimento.PRESENCIAL,
                Instant.parse("2026-06-10T10:00:00Z"));
    }
}
