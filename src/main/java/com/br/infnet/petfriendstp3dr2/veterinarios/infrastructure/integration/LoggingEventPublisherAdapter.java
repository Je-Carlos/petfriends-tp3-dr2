package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.integration;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.EventPublisherPort;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.EventoDominio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
class LoggingEventPublisherAdapter implements EventPublisherPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingEventPublisherAdapter.class);

    @Override
    public void publicar(EventoDominio evento) {
        LOGGER.info("evento={} eventId={} aggregateId={} ocorridoEm={}",
                evento.tipo(), evento.eventId(), evento.aggregateId(), evento.ocorridoEm());
    }
}
