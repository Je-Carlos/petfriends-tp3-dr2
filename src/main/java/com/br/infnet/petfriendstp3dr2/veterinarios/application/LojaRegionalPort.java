package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import java.util.UUID;

public interface LojaRegionalPort {
    boolean existe(UUID lojaId);
    UUID buscarLojaPorCep(String cep);
}
