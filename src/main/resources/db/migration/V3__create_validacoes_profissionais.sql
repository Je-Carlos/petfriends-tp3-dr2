create table validacoes_profissionais (
    id uuid primary key,
    veterinario_id uuid not null references veterinarios(id),
    status varchar(30) not null,
    mensagem varchar(500),
    validado_em timestamp with time zone not null
);

create index idx_validacoes_veterinario
    on validacoes_profissionais(veterinario_id, validado_em desc);
