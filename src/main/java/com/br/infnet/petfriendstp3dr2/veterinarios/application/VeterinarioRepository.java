package com.br.infnet.petfriendstp3dr2.veterinarios.application;

import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VeterinarioRepository {
    Veterinario salvar(Veterinario veterinario);
    Optional<Veterinario> buscarPorId(UUID id);
    boolean existePorCrmv(String numero, String uf);
    List<Veterinario> listar(UUID lojaId, String especialidade);
}
