-- =====================================================
-- Sistema de Gestão de Catequese - Turmas e Alocações
-- Migration V7: Criação de turmas e alocação de catecúmenos
-- Data: 2025-02-11
-- =====================================================

-- Inserir Turmas para o ano letivo ativo
INSERT INTO turmas (centro_id, sala_id, horario_id, etapa_id, ano_letivo_id, nome, capacidade_maxima, created_at) VALUES
-- Centro São João Baptista
(1, 1, 1, (SELECT id FROM etapas WHERE nome = 'Primeira Comunhão'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma A - Primeira Comunhão', 25, NOW()),
(1, 2, 2, (SELECT id FROM etapas WHERE nome = 'Perseverança'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma B - Perseverança', 20, NOW()),
(1, 1, 3, (SELECT id FROM etapas WHERE nome = 'Confirmação'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma C - Confirmação', 25, NOW()),

-- Centro Nossa Senhora de Fátima  
(2, 3, 1, (SELECT id FROM etapas WHERE nome = 'Primeira Comunhão'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma D - Primeira Comunhão', 30, NOW()),
(2, 4, 2, (SELECT id FROM etapas WHERE nome = 'Perseverança'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma E - Perseverança', 15, NOW()),
(2, 3, 4, (SELECT id FROM etapas WHERE nome = 'Confirmação'), (SELECT id FROM anos_letivos WHERE ativo = TRUE), 'Turma F - Confirmação', 30, NOW());

-- Associar Catequistas às Turmas
INSERT INTO turma_catequistas (turma_id, catequista_id, tipo, created_at) VALUES
-- Centro São João Baptista
(1, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'maria.silva@email.pt')), 'PRINCIPAL', NOW()),
(2, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'joao.santos@email.pt')), 'PRINCIPAL', NOW()),
(3, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'ana.costa@email.pt')), 'PRINCIPAL', NOW()),

-- Centro Nossa Senhora de Fátima
(4, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'pedro.oliveira@email.pt')), 'PRINCIPAL', NOW()),
(5, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'carla.ferreira@email.pt')), 'PRINCIPAL', NOW()),
(6, (SELECT id FROM catequistas WHERE usuario_id = (SELECT id FROM usuarios WHERE email = 'luis.rodrigues@email.pt')), 'PRINCIPAL', NOW());

-- Alocar Catecúmenos às Turmas baseado nas suas matrículas
INSERT INTO turma_catecumenos (turma_id, catecumeno_id, matricula_id, created_at)
SELECT 
    t.id as turma_id,
    m.catecumeno_id,
    m.id as matricula_id,
    NOW()
FROM matriculas m
JOIN turmas t ON m.centro_id = t.centro_id 
    AND m.etapa_id = t.etapa_id 
    AND m.ano_letivo_id = t.ano_letivo_id
WHERE m.estado = 'ATIVA'
ORDER BY m.catecumeno_id;

-- Inserir algumas Sessões de exemplo
INSERT INTO sessoes (turma_id, data_sessao, hora_inicio, hora_fim, tema, estado, created_at) VALUES
(1, '2024-10-05', '09:00:00', '10:00:00', 'A Criação do Mundo', 'REALIZADA', NOW()),
(1, '2024-10-12', '09:00:00', '10:00:00', 'Noé e a Arca', 'REALIZADA', NOW()),
(1, '2024-10-19', '09:00:00', '10:00:00', 'Abraão, o Pai da Fé', 'REALIZADA', NOW()),
(1, '2024-10-26', '09:00:00', '10:00:00', 'Moisés e os Dez Mandamentos', 'REALIZADA', NOW()),
(1, '2024-11-02', '09:00:00', '10:00:00', 'David, o Rei Pastor', 'REALIZADA', NOW()),

(2, '2024-10-05', '10:15:00', '11:15:00', 'Jesus, o Filho de Deus', 'REALIZADA', NOW()),
(2, '2024-10-12', '10:15:00', '11:15:00', 'Os Milagres de Jesus', 'REALIZADA', NOW()),
(2, '2024-10-19', '10:15:00', '11:15:00', 'As Parábolas', 'REALIZADA', NOW()),
(2, '2024-10-26', '10:15:00', '11:15:00', 'A Paixão de Cristo', 'REALIZADA', NOW()),
(2, '2024-11-02', '10:15:00', '11:15:00', 'A Ressurreição', 'REALIZADA', NOW());

-- Inserir Presenças de exemplo (com variação realista)
INSERT INTO presencas (sessao_id, catecumeno_id, presente, created_at)
SELECT 
    s.id,
    tc.catecumeno_id,
    CASE 
        WHEN RAND() > 0.15 THEN TRUE  -- 85% de presença média
        ELSE FALSE 
    END,
    NOW()
FROM sessoes s
JOIN turma_catecumenos tc ON s.turma_id = tc.turma_id AND tc.ativo = TRUE
WHERE s.estado = 'REALIZADA';

-- Inserir alguns Sacramentos já recebidos
INSERT INTO catecumeno_sacramentos (catecumeno_id, sacramento_id, data_sacramento, centro_id, created_at)
SELECT 
    c.id,
    (SELECT id FROM sacramentos WHERE nome = 'Batismo'),
    DATE_SUB(c.data_nascimento, INTERVAL -FLOOR(RAND() * 365) DAY), -- Batismo após nascimento
    CASE WHEN c.id % 2 = 1 THEN 1 ELSE 2 END,
    NOW()
FROM catecumenos c
WHERE TIMESTAMPDIFF(YEAR, c.data_nascimento, CURDATE()) >= 8; -- Apenas para os mais velhos

-- Inserir Calendário de Sacramentos para o próximo período
INSERT INTO calendario_sacramentos (sacramento_id, centro_id, data_prevista, hora_inicio, local_cerimonia, celebrante, estado, created_at) VALUES
((SELECT id FROM sacramentos WHERE nome = 'Primeira Comunhão'), 1, '2025-05-11', '10:00:00', 'Igreja Paroquial São João Baptista', 'Padre António Silva', 'AGENDADO', NOW()),
((SELECT id FROM sacramentos WHERE nome = 'Primeira Comunhão'), 2, '2025-05-18', '10:00:00', 'Igreja Nossa Senhora de Fátima', 'Padre Manuel Costa', 'AGENDADO', NOW()),
((SELECT id FROM sacramentos WHERE nome = 'Confirmação'), 1, '2025-06-15', '15:00:00', 'Igreja Paroquial São João Baptista', 'Bispo Dom João', 'AGENDADO', NOW()),
((SELECT id FROM sacramentos WHERE nome = 'Confirmação'), 2, '2025-06-22', '15:00:00', 'Igreja Nossa Senhora de Fátima', 'Bispo Dom João', 'AGENDADO', NOW());