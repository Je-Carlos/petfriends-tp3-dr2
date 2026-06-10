package com.br.infnet.petfriendstp3dr2.veterinarios.application;

public interface ValidacaoProfissionalPort {
    ResultadoValidacaoProfissional validar(String numeroCrmv, String ufCrmv);
}
