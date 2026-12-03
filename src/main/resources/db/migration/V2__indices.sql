create index idx_evento_data on evento (data);
create index idx_evento_status on evento (status);
create index idx_evento_categoria on evento (categoria_id);
create index idx_evento_local on evento (local_id);
create index idx_evento_nome on evento (lower(nome));

create index idx_inscricao_evento_status on inscricao (evento_id, status);
create index idx_inscricao_participante_status on inscricao (participante_id, status);
create index idx_inscricao_data on inscricao (data_inscricao);

create index idx_participante_nome on participante (lower(nome));
create index idx_participante_email on participante (lower(email));
create index idx_participante_cpf on participante (cpf);

create index idx_categoria_nome on categoria (lower(nome));
create index idx_local_nome on local (lower(nome));
create index idx_local_cidade on local (lower(cidade));
