package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioRepository;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Crmv;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.StatusValidacaoProfissional;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class JpaVeterinarioRepositoryAdapter implements VeterinarioRepository {

    private final SpringDataVeterinarioRepository repository;

    JpaVeterinarioRepositoryAdapter(SpringDataVeterinarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public Veterinario salvar(Veterinario veterinario) {
        VeterinarioJpaEntity entity = repository.findById(veterinario.id())
                .orElseGet(VeterinarioJpaEntity::new);
        entity.id = veterinario.id();
        entity.nome = veterinario.nome();
        entity.emailProfissional = veterinario.emailProfissional();
        entity.telefone = veterinario.telefone();
        entity.crmvNumero = veterinario.crmv().numero();
        entity.crmvUf = veterinario.crmv().uf();
        entity.lojaPrincipalId = veterinario.lojaPrincipalId();
        entity.statusValidacao = veterinario.statusValidacao().name();
        entity.validadoEm = veterinario.validadoEm();
        entity.ativo = veterinario.ativo();
        entity.criadoEm = veterinario.criadoEm();
        entity.atualizadoEm = veterinario.atualizadoEm();
        entity.especialidades.clear();
        entity.especialidades.addAll(veterinario.especialidades().stream()
                .map(Especialidade::nome).toList());
        return mapear(repository.save(entity));
    }

    @Override
    public Optional<Veterinario> buscarPorId(UUID id) {
        return repository.findById(id).map(this::mapear);
    }

    @Override
    public boolean existePorCrmv(String numero, String uf) {
        return repository.existsByCrmvNumeroAndCrmvUf(numero, uf);
    }

    @Override
    public List<Veterinario> listar(UUID lojaId, String especialidade) {
        return repository.findAll().stream()
                .filter(item -> lojaId == null || lojaId.equals(item.lojaPrincipalId))
                .filter(item -> especialidade == null || item.especialidades.contains(especialidade))
                .map(this::mapear)
                .toList();
    }

    private Veterinario mapear(VeterinarioJpaEntity entity) {
        return Veterinario.restaurar(entity.id, entity.nome, entity.emailProfissional,
                entity.telefone, new Crmv(entity.crmvNumero, entity.crmvUf),
                entity.especialidades.stream().map(Especialidade::new)
                        .collect(Collectors.toSet()),
                entity.lojaPrincipalId,
                StatusValidacaoProfissional.valueOf(entity.statusValidacao),
                entity.validadoEm, entity.ativo, entity.criadoEm, entity.atualizadoEm);
    }
}
