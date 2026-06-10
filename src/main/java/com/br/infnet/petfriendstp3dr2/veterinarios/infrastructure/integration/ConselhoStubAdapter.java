package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.ResultadoValidacaoProfissional;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.ValidacaoProfissionalPort;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
class ConselhoStubAdapter implements ValidacaoProfissionalPort {

    @Override
    public ResultadoValidacaoProfissional validar(String numeroCrmv, String ufCrmv) {
        return new ResultadoValidacaoProfissional(StatusValidacaoProfissional.VALIDADO,
                "Validação acadêmica simulada");
    }
}
