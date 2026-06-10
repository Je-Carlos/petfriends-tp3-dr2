create table disponibilidades_veterinario (
    id uuid primary key,
    veterinario_id uuid not null references veterinarios(id),
    loja_id uuid not null,
    inicio timestamp with time zone not null,
    fim timestamp with time zone not null,
    tipo_atendimento varchar(20) not null,
    status varchar(20) not null,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    version bigint not null default 0,
    constraint ck_disponibilidade_periodo check (fim > inicio)
);

create index idx_disponibilidade_busca
    on disponibilidades_veterinario(loja_id, status, inicio, fim);
create index idx_disponibilidade_veterinario
    on disponibilidades_veterinario(veterinario_id, status);
