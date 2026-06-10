package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.grpc;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.RecursoNaoEncontradoException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioService;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.RegraNegocioException;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ListarVeterinariosDisponiveisRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ListarVeterinariosDisponiveisResponse;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ObterVeterinarioRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ValidarAptidaoRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ValidarAptidaoResponse;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.VeterinarioConsultaServiceGrpc;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.VeterinarioResponse;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class VeterinarioGrpcService
        extends VeterinarioConsultaServiceGrpc.VeterinarioConsultaServiceImplBase {

    private final VeterinarioService service;

    public VeterinarioGrpcService(VeterinarioService service) {
        this.service = service;
    }

    @Override
    public void obterVeterinario(ObterVeterinarioRequest request,
            StreamObserver<VeterinarioResponse> responseObserver) {
        executar(responseObserver, () -> mapear(service.buscar(uuid(request.getVeterinarioId()))));
    }

    @Override
    public void listarVeterinariosDisponiveis(ListarVeterinariosDisponiveisRequest request,
            StreamObserver<ListarVeterinariosDisponiveisResponse> responseObserver) {
        executar(responseObserver, () -> {
            var veterinarios = service.listarDisponiveis(uuid(request.getLojaId()),
                    request.getEspecialidade(), instante(request.getDataInicio()),
                    instante(request.getDataFim()));
            return ListarVeterinariosDisponiveisResponse.newBuilder()
                    .addAllVeterinarios(veterinarios.stream().map(this::mapear).toList())
                    .build();
        });
    }

    @Override
    public void validarAptidaoParaConsulta(ValidarAptidaoRequest request,
            StreamObserver<ValidarAptidaoResponse> responseObserver) {
        executar(responseObserver, () -> {
            boolean apto = service.validarAptidao(uuid(request.getVeterinarioId()),
                    instante(request.getDataHoraConsulta()));
            return ValidarAptidaoResponse.newBuilder()
                    .setApto(apto)
                    .setMotivo(apto ? "Veterinário apto e disponível"
                            : "Veterinário inativo, inválido ou indisponível")
                    .build();
        });
    }

    private VeterinarioResponse mapear(Veterinario veterinario) {
        return VeterinarioResponse.newBuilder()
                .setVeterinarioId(veterinario.id().toString())
                .setNome(veterinario.nome())
                .setCrmv(veterinario.crmv().numero())
                .setUfCrmv(veterinario.crmv().uf())
                .addAllEspecialidades(veterinario.especialidades().stream()
                        .map(Especialidade::nome).sorted().toList())
                .setStatusValidacao(veterinario.statusValidacao().name())
                .build();
    }

    private UUID uuid(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw Status.INVALID_ARGUMENT.withDescription("UUID inválido").asRuntimeException();
        }
    }

    private Instant instante(String value) {
        try {
            return Instant.parse(value);
        } catch (Exception exception) {
            throw Status.INVALID_ARGUMENT.withDescription("Data deve estar em ISO-8601").asRuntimeException();
        }
    }

    private <T> void executar(StreamObserver<T> observer, Operation<T> operation) {
        try {
            observer.onNext(operation.execute());
            observer.onCompleted();
        } catch (io.grpc.StatusRuntimeException exception) {
            observer.onError(exception);
        } catch (RecursoNaoEncontradoException exception) {
            observer.onError(Status.NOT_FOUND.withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (RegraNegocioException exception) {
            observer.onError(Status.FAILED_PRECONDITION.withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (IntegracaoIndisponivelException exception) {
            observer.onError(Status.UNAVAILABLE.withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (Exception exception) {
            observer.onError(Status.INTERNAL.withDescription("Falha interna").asRuntimeException());
        }
    }

    @FunctionalInterface
    private interface Operation<T> {
        T execute();
    }
}
