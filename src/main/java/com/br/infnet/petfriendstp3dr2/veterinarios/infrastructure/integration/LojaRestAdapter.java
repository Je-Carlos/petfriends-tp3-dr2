package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.LojaRegionalPort;
import java.time.Duration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@Profile("!dev")
public class LojaRestAdapter implements LojaRegionalPort {

    private final RestClient client;
    @SuppressWarnings("unused")
    private final Duration timeout;

    @Autowired
    public LojaRestAdapter(RestClient.Builder builder,
            @Value("${petfriends.integracoes.lojas.base-url}") String baseUrl,
            @Value("${petfriends.integracoes.timeout}") Duration timeout) {
        this(builder.baseUrl(baseUrl).build(), timeout);
    }

    LojaRestAdapter(RestClient client, Duration timeout) {
        this.client = client;
        this.timeout = timeout;
    }

    @Override
    public boolean existe(UUID lojaId) {
        try {
            client.get().uri("/api/v1/lojas/{id}", lojaId).retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException.NotFound exception) {
            return false;
        } catch (RestClientException exception) {
            throw new IntegracaoIndisponivelException("Serviço de lojas indisponível", exception);
        }
    }

    @Override
    public UUID buscarLojaPorCep(String cep) {
        try {
            LojaResponse response = client.get()
                    .uri(uri -> uri.path("/api/v1/lojas/responsavel")
                            .queryParam("cep", cep).build())
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, httpResponse) -> {
                        throw new IntegracaoIndisponivelException(
                                "Não foi possível resolver a loja responsável");
                    })
                    .body(LojaResponse.class);
            if (response == null || response.id() == null) {
                throw new IntegracaoIndisponivelException("Resposta inválida do serviço de lojas");
            }
            return response.id();
        } catch (IntegracaoIndisponivelException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new IntegracaoIndisponivelException("Serviço de lojas indisponível", exception);
        }
    }

    private record LojaResponse(UUID id) {
    }
}
