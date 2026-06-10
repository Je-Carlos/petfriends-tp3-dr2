package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.grpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.RecursoNaoEncontradoException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioService;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Crmv;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ListarVeterinariosDisponiveisRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ListarVeterinariosDisponiveisResponse;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ObterVeterinarioRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ValidarAptidaoRequest;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.ValidarAptidaoResponse;
import com.br.infnet.petfriendstp3dr2.veterinarios.grpc.v1.VeterinarioResponse;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VeterinarioGrpcServiceTest {

    @Mock VeterinarioService applicationService;

    @Test
    void obtemVeterinarioPeloContratoGrpc() {
        UUID id = UUID.randomUUID();
        when(applicationService.buscar(id)).thenReturn(Veterinario.novo(id, "Ana",
                "ana@petfriends.com", "21999999999", new Crmv("12345", "RJ"),
                Set.of(new Especialidade("Dermatologia")), UUID.randomUUID(), Instant.now()));
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<VeterinarioResponse>();

        grpc.obterVeterinario(ObterVeterinarioRequest.newBuilder()
                .setVeterinarioId(id.toString()).build(), observer);

        assertThat(observer.value.getNome()).isEqualTo("Ana");
        assertThat(observer.completed).isTrue();
    }

    @Test
    void listaVeterinariosDisponiveisPeloContratoGrpc() {
        UUID lojaId = UUID.randomUUID();
        UUID veterinarioId = UUID.randomUUID();
        Instant inicio = Instant.parse("2030-01-01T09:00:00Z");
        Instant fim = Instant.parse("2030-01-01T10:00:00Z");
        when(applicationService.listarDisponiveis(lojaId, "Dermatologia", inicio, fim))
                .thenReturn(List.of(veterinario(veterinarioId, lojaId)));
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<ListarVeterinariosDisponiveisResponse>();

        grpc.listarVeterinariosDisponiveis(ListarVeterinariosDisponiveisRequest.newBuilder()
                .setLojaId(lojaId.toString())
                .setEspecialidade("Dermatologia")
                .setDataInicio(inicio.toString())
                .setDataFim(fim.toString())
                .build(), observer);

        assertThat(observer.value.getVeterinariosList())
                .extracting(VeterinarioResponse::getVeterinarioId)
                .containsExactly(veterinarioId.toString());
        assertThat(observer.completed).isTrue();
    }

    @Test
    void validaAptidaoPeloContratoGrpc() {
        UUID id = UUID.randomUUID();
        Instant dataHora = Instant.parse("2030-01-01T09:30:00Z");
        when(applicationService.validarAptidao(id, dataHora)).thenReturn(true);
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<ValidarAptidaoResponse>();

        grpc.validarAptidaoParaConsulta(ValidarAptidaoRequest.newBuilder()
                .setVeterinarioId(id.toString())
                .setDataHoraConsulta(dataHora.toString())
                .build(), observer);

        assertThat(observer.value.getApto()).isTrue();
        assertThat(observer.value.getMotivo()).isEqualTo("Veterinário apto e disponível");
    }

    @Test
    void retornaInvalidArgumentParaUuidInvalido() {
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<VeterinarioResponse>();

        grpc.obterVeterinario(ObterVeterinarioRequest.newBuilder()
                .setVeterinarioId("invalido").build(), observer);

        assertThat(observer.status().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
    }

    @Test
    void retornaInvalidArgumentParaDataInvalida() {
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<ValidarAptidaoResponse>();

        grpc.validarAptidaoParaConsulta(ValidarAptidaoRequest.newBuilder()
                .setVeterinarioId(UUID.randomUUID().toString())
                .setDataHoraConsulta("amanha")
                .build(), observer);

        assertThat(observer.status().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
    }

    @Test
    void retornaNotFoundParaVeterinarioInexistente() {
        UUID id = UUID.randomUUID();
        doThrow(new RecursoNaoEncontradoException("Veterinário não encontrado"))
                .when(applicationService).buscar(id);
        var grpc = new VeterinarioGrpcService(applicationService);
        var observer = new CapturingObserver<VeterinarioResponse>();

        grpc.obterVeterinario(ObterVeterinarioRequest.newBuilder()
                .setVeterinarioId(id.toString()).build(), observer);

        assertThat(observer.status().getCode()).isEqualTo(Status.Code.NOT_FOUND);
    }

    private Veterinario veterinario(UUID id, UUID lojaId) {
        return Veterinario.novo(id, "Ana", "ana@petfriends.com", "21999999999",
                new Crmv("12345", "RJ"), Set.of(new Especialidade("Dermatologia")),
                lojaId, Instant.now());
    }

    private static class CapturingObserver<T> implements StreamObserver<T> {
        T value;
        boolean completed;
        Throwable error;
        @Override public void onNext(T value) { this.value = value; }
        @Override public void onError(Throwable throwable) { this.error = throwable; }
        @Override public void onCompleted() { this.completed = true; }

        Status status() {
            return Status.fromThrowable(error);
        }
    }
}
