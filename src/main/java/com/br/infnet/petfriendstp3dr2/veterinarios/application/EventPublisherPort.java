package com.br.infnet.petfriendstp3dr2.veterinarios.application;

public interface EventPublisherPort {
    void publicar(EventoDominio evento);
}
