package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.LojaRegionalPort;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
class LojaStubAdapter implements LojaRegionalPort {

    @Override
    public boolean existe(UUID lojaId) {
        return lojaId != null;
    }

    @Override
    public UUID buscarLojaPorCep(String cep) {
        return UUID.nameUUIDFromBytes(("loja-" + cep).getBytes(StandardCharsets.UTF_8));
    }
}
