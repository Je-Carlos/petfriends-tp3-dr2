package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import java.util.Set;
import java.util.UUID;

public record CadastrarVeterinarioCommand(
        String nome,
        String emailProfissional,
        String telefone,
        String numeroCrmv,
        String ufCrmv,
        Set<String> especialidades,
        UUID lojaPrincipalId) {
}
