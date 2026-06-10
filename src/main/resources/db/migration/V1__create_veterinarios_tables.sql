create table veterinarios (
    id uuid primary key,
    nome varchar(150) not null,
    email_profissional varchar(180) not null,
    telefone varchar(30) not null,
    crmv_numero varchar(30) not null,
    crmv_uf varchar(2) not null,
    loja_principal_id uuid not null,
    status_validacao varchar(20) not null,
    validado_em timestamp with time zone,
    ativo boolean not null default false,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    version bigint not null default 0,
    constraint uk_veterinarios_crmv unique (crmv_numero, crmv_uf)
);

create table veterinario_especialidades (
    veterinario_id uuid not null references veterinarios(id) on delete cascade,
    especialidade varchar(100) not null,
    primary key (veterinario_id, especialidade)
);

create index idx_veterinarios_loja on veterinarios(loja_principal_id);
create index idx_veterinarios_status on veterinarios(status_validacao, ativo);
