package com.br.infnet.petfriendstp3dr2.veterinarios.application;

public class IntegracaoIndisponivelException extends RuntimeException {
    public IntegracaoIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }

    public IntegracaoIndisponivelException(String message) {
        super(message);
    }
}
