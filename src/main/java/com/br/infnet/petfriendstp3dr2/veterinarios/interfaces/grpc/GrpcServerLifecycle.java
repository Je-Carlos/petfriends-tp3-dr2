package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "petfriends.grpc.enabled", havingValue = "true", matchIfMissing = true)
class GrpcServerLifecycle implements SmartLifecycle {

    private final VeterinarioGrpcService service;
    private final int port;
    private volatile boolean running;
    private Server server;

    GrpcServerLifecycle(VeterinarioGrpcService service,
            @Value("${petfriends.grpc.port:9090}") int port) {
        this.service = service;
        this.port = port;
    }

    @Override
    public void start() {
        try {
            server = ServerBuilder.forPort(port).addService(service).build().start();
            running = true;
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível iniciar o servidor gRPC", exception);
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();
            try {
                server.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
