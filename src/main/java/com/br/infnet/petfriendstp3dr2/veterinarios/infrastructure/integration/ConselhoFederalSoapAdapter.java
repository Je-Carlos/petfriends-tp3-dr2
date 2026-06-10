package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.ResultadoValidacaoProfissional;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.ValidacaoProfissionalPort;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.xml.sax.InputSource;

@Component
@Profile("!dev")
public class ConselhoFederalSoapAdapter implements ValidacaoProfissionalPort {

    private final URI endpoint;
    private final Duration timeout;
    private final HttpClient client;

    @Autowired
    public ConselhoFederalSoapAdapter(
            @Value("${petfriends.integracoes.conselho.url}") String endpoint,
            @Value("${petfriends.integracoes.timeout}") Duration timeout) {
        this(URI.create(endpoint), timeout);
    }

    ConselhoFederalSoapAdapter(URI endpoint, Duration timeout) {
        this.endpoint = endpoint;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public ResultadoValidacaoProfissional validar(String numeroCrmv, String ufCrmv) {
        String envelope = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                  <soap:Body>
                    <ValidarCrmvRequest xmlns="https://petfriends.infnet.br/conselho/v1">
                      <numero>%s</numero><uf>%s</uf>
                    </ValidarCrmvRequest>
                  </soap:Body>
                </soap:Envelope>
                """.formatted(numeroCrmv, ufCrmv);
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .timeout(timeout)
                .header("Content-Type", "text/xml; charset=UTF-8")
                .header("SOAPAction", "ValidarCrmv")
                .POST(HttpRequest.BodyPublishers.ofString(envelope))
                .build();
        try {
            HttpResponse<String> response = client.send(request,
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 500) {
                throw new IntegracaoIndisponivelException("Conselho veterinário indisponível");
            }
            if (response.statusCode() >= 400) {
                return new ResultadoValidacaoProfissional(
                        StatusValidacaoProfissional.REJEITADO,
                        "Conselho rejeitou a solicitação");
            }
            return traduzir(response.body());
        } catch (IntegracaoIndisponivelException exception) {
            throw exception;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IntegracaoIndisponivelException(
                    "Consulta ao Conselho veterinário interrompida", exception);
        } catch (Exception exception) {
            throw new IntegracaoIndisponivelException(
                    "Falha ao consultar o Conselho veterinário", exception);
        }
    }

    private ResultadoValidacaoProfissional traduzir(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        var document = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
        String statusExterno = texto(document, "status");
        String mensagem = texto(document, "mensagem");
        StatusValidacaoProfissional status = Map.of(
                "REGULAR", StatusValidacaoProfissional.VALIDADO,
                "IRREGULAR", StatusValidacaoProfissional.REJEITADO,
                "NAO_ENCONTRADO", StatusValidacaoProfissional.REJEITADO,
                "SUSPENSO", StatusValidacaoProfissional.SUSPENSO,
                "EXPIRADO", StatusValidacaoProfissional.EXPIRADO)
                .getOrDefault(statusExterno, StatusValidacaoProfissional.REJEITADO);
        return new ResultadoValidacaoProfissional(status, mensagem);
    }

    private String texto(org.w3c.dom.Document document, String localName) {
        var nodes = document.getElementsByTagNameNS("*", localName);
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent().trim();
    }
}
