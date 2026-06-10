package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

@WireMockTest
class LojaRestAdapterTest {

    @Test
    void resolveLojaPorCep(WireMockRuntimeInfo wireMock) {
        UUID lojaId = UUID.randomUUID();
        wireMock.getWireMock().register(get("/api/v1/lojas/responsavel?cep=22290040")
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":\"" + lojaId + "\"}")));
        var adapter = new LojaRestAdapter(
                RestClient.builder().baseUrl(wireMock.getHttpBaseUrl()).build(),
                Duration.ofSeconds(2));

        assertThat(adapter.buscarLojaPorCep("22290040")).isEqualTo(lojaId);
    }

    @Test
    void confirmaLojaExistente(WireMockRuntimeInfo wireMock) {
        UUID lojaId = UUID.randomUUID();
        wireMock.getWireMock().register(get("/api/v1/lojas/" + lojaId)
                .willReturn(aResponse().withStatus(200)));
        var adapter = adapter(wireMock);

        assertThat(adapter.existe(lojaId)).isTrue();
    }

    @Test
    void retornaFalsoParaLojaInexistente(WireMockRuntimeInfo wireMock) {
        UUID lojaId = UUID.randomUUID();
        wireMock.getWireMock().register(get("/api/v1/lojas/" + lojaId)
                .willReturn(aResponse().withStatus(404)));
        var adapter = adapter(wireMock);

        assertThat(adapter.existe(lojaId)).isFalse();
    }

    @Test
    void rejeitaRespostaSemIdentificadorDeLoja(WireMockRuntimeInfo wireMock) {
        wireMock.getWireMock().register(get("/api/v1/lojas/responsavel?cep=22290040")
                .willReturn(aResponse().withHeader("Content-Type", "application/json")
                        .withBody("{}")));
        var adapter = adapter(wireMock);

        assertThatThrownBy(() -> adapter.buscarLojaPorCep("22290040"))
                .isInstanceOf(IntegracaoIndisponivelException.class);
    }

    @Test
    void traduzErroDoServicoComoIndisponibilidade(WireMockRuntimeInfo wireMock) {
        wireMock.getWireMock().register(get("/api/v1/lojas/responsavel?cep=22290040")
                .willReturn(aResponse().withStatus(503)));
        var adapter = adapter(wireMock);

        assertThatThrownBy(() -> adapter.buscarLojaPorCep("22290040"))
                .isInstanceOf(IntegracaoIndisponivelException.class);
    }

    private LojaRestAdapter adapter(WireMockRuntimeInfo wireMock) {
        return new LojaRestAdapter(
                RestClient.builder().baseUrl(wireMock.getHttpBaseUrl()).build(),
                Duration.ofSeconds(2));
    }
}
