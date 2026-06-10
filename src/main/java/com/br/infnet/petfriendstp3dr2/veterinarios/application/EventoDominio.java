package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import java.time.Instant;
import java.util.UUID;

public record EventoDominio(UUID eventId, String tipo, UUID aggregateId, Instant ocorridoEm) {
}
