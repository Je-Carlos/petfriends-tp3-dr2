package com.br.infnet.petfriendstp3dr2.veterinarios.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.VeterinarioRepository;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Crmv;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Especialidade;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.Veterinario;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaVeterinarioRepositoryAdapter.class)
class JpaVeterinarioRepositoryAdapterTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    VeterinarioRepository repository;

    @Test
    void persisteERestauraAgregado() {
        UUID id = UUID.randomUUID();
        Veterinario veterinario = Veterinario.novo(id, "Ana Souza", "ana@petfriends.com",
                "21999999999", new Crmv("12345", "RJ"),
                Set.of(new Especialidade("Dermatologia")), UUID.randomUUID(),
                Instant.parse("2026-06-10T10:00:00Z"));

        repository.salvar(veterinario);

        assertThat(repository.buscarPorId(id)).get()
                .extracting(Veterinario::nome, item -> item.crmv().numero())
                .containsExactly("Ana Souza", "12345");
    }
}
