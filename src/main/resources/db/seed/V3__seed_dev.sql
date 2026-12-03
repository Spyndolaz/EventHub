-- Dados de demonstracao carregados apenas em ambientes de desenvolvimento.
-- Datas sao relativas para manter a demonstracao sempre atual.

insert into categoria (nome, descricao) values
    ('Tecnologia', 'Eventos sobre desenvolvimento, dados e inovacao'),
    ('Esportes', 'Competicoes, treinos e atividades fisicas'),
    ('Cultura', 'Musica, teatro, cinema e artes'),
    ('Negocios', 'Palestras e encontros sobre empreendedorismo');

insert into local (nome, cidade, endereco, capacidade_maxima) values
    ('Centro de Convencoes', 'Joinville', 'Av. das Nacoes, 1200', 500),
    ('Auditorio Inovacao', 'Joinville', 'Rua Blumenau, 45', 150),
    ('Arena Esportiva', 'Joinville', 'Rua dos Atletas, 800', 300);

insert into participante (nome, cpf, email, telefone) values
    ('Ana Souza', '12345678901', 'ana.souza@example.com', '47999990001'),
    ('Bruno Lima', '23456789012', 'bruno.lima@example.com', '47999990002'),
    ('Carla Mendes', '34567890123', 'carla.mendes@example.com', '47999990003'),
    ('Diego Rocha', '45678901234', 'diego.rocha@example.com', '47999990004'),
    ('Elena Prado', '56789012345', 'elena.prado@example.com', '47999990005'),
    ('Felipe Nunes', '67890123456', 'felipe.nunes@example.com', '47999990006');

insert into evento (
    nome,
    descricao,
    data,
    horario,
    limite_participantes,
    status,
    motivo_fechamento,
    categoria_id,
    local_id
) values
    (
        'Workshop de Spring Boot',
        'Construcao de APIs REST com Spring Boot e PostgreSQL.',
        current_date,
        '09:00',
        2,
        'FECHADO',
        'LOTACAO',
        (select id_categoria from categoria where nome = 'Tecnologia'),
        (select id_local from local where nome = 'Auditorio Inovacao')
    ),
    (
        'Meetup de Vue 3',
        'Composicao, Pinia e boas praticas no frontend moderno.',
        current_date + 1,
        '19:00',
        3,
        'ABERTO',
        null,
        (select id_categoria from categoria where nome = 'Tecnologia'),
        (select id_local from local where nome = 'Arena Esportiva')
    ),
    (
        'Corrida da Inovacao',
        'Corrida de 5 km com arrecadacao de alimentos.',
        current_date + 3,
        '07:30',
        100,
        'ABERTO',
        null,
        (select id_categoria from categoria where nome = 'Esportes'),
        (select id_local from local where nome = 'Centro de Convencoes')
    ),
    (
        'Noite de Jazz',
        'Apresentacao de artistas locais e convidados.',
        current_date + 7,
        '20:00',
        120,
        'ABERTO',
        null,
        (select id_categoria from categoria where nome = 'Cultura'),
        (select id_local from local where nome = 'Centro de Convencoes')
    ),
    (
        'Encontro de Empreendedores',
        'Rodada de conversas sobre gestao e crescimento.',
        current_date + 10,
        '18:30',
        80,
        'FECHADO',
        'MANUAL',
        (select id_categoria from categoria where nome = 'Negocios'),
        (select id_local from local where nome = 'Auditorio Inovacao')
    ),
    (
        'Feira de Tecnologia',
        'Exposicao de projetos e solucoes tecnologicas.',
        current_date - 2,
        '10:00',
        200,
        'CANCELADO',
        null,
        (select id_categoria from categoria where nome = 'Tecnologia'),
        (select id_local from local where nome = 'Centro de Convencoes')
    );

insert into inscricao (data_inscricao, status, participante_id, evento_id) values
    (
        current_date - 1,
        'ATIVA',
        (select id_participante from participante where cpf = '12345678901'),
        (select id_evento from evento where nome = 'Workshop de Spring Boot')
    ),
    (
        current_date - 1,
        'ATIVA',
        (select id_participante from participante where cpf = '23456789012'),
        (select id_evento from evento where nome = 'Workshop de Spring Boot')
    ),
    (
        current_date,
        'ATIVA',
        (select id_participante from participante where cpf = '34567890123'),
        (select id_evento from evento where nome = 'Meetup de Vue 3')
    ),
    (
        current_date - 1,
        'ATIVA',
        (select id_participante from participante where cpf = '45678901234'),
        (select id_evento from evento where nome = 'Meetup de Vue 3')
    ),
    (
        current_date - 2,
        'CANCELADA',
        (select id_participante from participante where cpf = '56789012345'),
        (select id_evento from evento where nome = 'Meetup de Vue 3')
    ),
    (
        current_date - 5,
        'ATIVA',
        (select id_participante from participante where cpf = '67890123456'),
        (select id_evento from evento where nome = 'Corrida da Inovacao')
    ),
    (
        current_date - 3,
        'ATIVA',
        (select id_participante from participante where cpf = '12345678901'),
        (select id_evento from evento where nome = 'Noite de Jazz')
    ),
    (
        current_date - 3,
        'CANCELADA',
        (select id_participante from participante where cpf = '23456789012'),
        (select id_evento from evento where nome = 'Noite de Jazz')
    );
