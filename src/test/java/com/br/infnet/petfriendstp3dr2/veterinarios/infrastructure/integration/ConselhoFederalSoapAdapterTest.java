package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;

@WireMockTest
class ConselhoFederalSoapAdapterTest {

    @Test
    void traduzRespostaSoapRegular(WireMockRuntimeInfo wireMock) {
        registrarResposta(wireMock, "REGULAR", "Registro ativo");
        var adapter = new ConselhoFederalSoapAdapter(
                URI.create(wireMock.getHttpBaseUrl() + "/ws"), Duration.ofSeconds(2));

        var resultado = adapter.validar("12345", "RJ");

        assertThat(resultado.status()).isEqualTo(StatusValidacaoProfissional.VALIDADO);
        verify(postRequestedFor(urlEqualTo("/ws"))
                .withRequestBody(containing("<numero>12345</numero>")));
    }

    @Test
    void traduzEstadosExternosParaModeloInterno(WireMockRuntimeInfo wireMock) {
        var adapter = new ConselhoFederalSoapAdapter(
                URI.create(wireMock.getHttpBaseUrl() + "/ws"), Duration.ofSeconds(2));

        registrarResposta(wireMock, "IRREGULAR", "Registro irregular");
        assertThat(adapter.validar("1", "RJ").status())
                .isEqualTo(StatusValidacaoProfissional.REJEITADO);

        registrarResposta(wireMock, "SUSPENSO", "Registro suspenso");
        assertThat(adapter.validar("2", "RJ").status())
                .isEqualTo(StatusValidacaoProfissional.SUSPENSO);

        registrarResposta(wireMock, "EXPIRADO", "Registro expirado");
        assertThat(adapter.validar("3", "RJ").status())
                .isEqualTo(StatusValidacaoProfissional.EXPIRADO);
    }

    @Test
    void traduzErroDoClienteComoRejeicao(WireMockRuntimeInfo wireMock) {
        wireMock.getWireMock().register(post("/ws").willReturn(aResponse().withStatus(400)));
        var adapter = new ConselhoFederalSoapAdapter(
                URI.create(wireMock.getHttpBaseUrl() + "/ws"), Duration.ofSeconds(2));

        var resultado = adapter.validar("12345", "RJ");

        assertThat(resultado.status()).isEqualTo(StatusValidacaoProfissional.REJEITADO);
    }

    @Test
    void traduzErroDoServidorComoIndisponibilidade(WireMockRuntimeInfo wireMock) {
        wireMock.getWireMock().register(post("/ws").willReturn(aResponse().withStatus(503)));
        var adapter = new ConselhoFederalSoapAdapter(
                URI.create(wireMock.getHttpBaseUrl() + "/ws"), Duration.ofSeconds(2));

        assertThatThrownBy(() -> adapter.validar("12345", "RJ"))
                .isInstanceOf(IntegracaoIndisponivelException.class);
    }

    @Test
    void rejeitaXmlSoapInvalido(WireMockRuntimeInfo wireMock) {
        wireMock.getWireMock().register(post("/ws").willReturn(aResponse()
                .withHeader("Content-Type", "text/xml")
                .withBody("<xml-invalido>")));
        var adapter = new ConselhoFederalSoapAdapter(
                URI.create(wireMock.getHttpBaseUrl() + "/ws"), Duration.ofSeconds(2));

        assertThatThrownBy(() -> adapter.validar("12345", "RJ"))
                .isInstanceOf(IntegracaoIndisponivelException.class);
    }

    private void registrarResposta(WireMockRuntimeInfo wireMock, String status, String mensagem) {
        wireMock.getWireMock().register(post("/ws").willReturn(aResponse()
                .withHeader("Content-Type", "text/xml")
                .withBody("""
                        <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                          <soap:Body>
                            <ValidarCrmvResponse xmlns="https://petfriends.infnet.br/conselho/v1">
                              <status>%s</status><mensagem>%s</mensagem>
                            </ValidarCrmvResponse>
                          </soap:Body>
                        </soap:Envelope>
                        """.formatted(status, mensagem))));
    }
}
