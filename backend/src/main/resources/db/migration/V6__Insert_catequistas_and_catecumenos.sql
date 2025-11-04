-- =====================================================
-- Sistema de Gestão de Catequese - Catequistas e Catecúmenos
-- Migration V6: Dados de catequistas e catecúmenos para testes
-- Data: 2025-02-11
-- =====================================================

-- Associar roles de catequista aos utilizadores
INSERT INTO usuario_roles (usuario_id, role_id, centro_id, created_at) 
SELECT u.id, r.id, 1, NOW()
FROM usuarios u, roles r 
WHERE u.email IN ('maria.silva@email.pt', 'joao.santos@email.pt', 'ana.costa@email.pt') 
AND r.nome = 'CATEQUISTA';

INSERT INTO usuario_roles (usuario_id, role_id, centro_id, created_at) 
SELECT u.id, r.id, 2, NOW()
FROM usuarios u, roles r 
WHERE u.email IN ('pedro.oliveira@email.pt', 'carla.ferreira@email.pt', 'luis.rodrigues@email.pt') 
AND r.nome = 'CATEQUISTA';

-- Inserir perfis de Catequistas
INSERT INTO catequistas (usuario_id, data_nascimento, genero, profissao, experiencia_anos, created_at) VALUES
((SELECT id FROM usuarios WHERE email = 'maria.silva@email.pt'), '1985-03-15', 'F', 'Professora', 5, NOW()),
((SELECT id FROM usuarios WHERE email = 'joao.santos@email.pt'), '1978-07-22', 'M', 'Engenheiro', 8, NOW()),
((SELECT id FROM usuarios WHERE email = 'ana.costa@email.pt'), '1990-11-08', 'F', 'Enfermeira', 3, NOW()),
((SELECT id FROM usuarios WHERE email = 'pedro.oliveira@email.pt'), '1982-01-30', 'M', 'Contador', 6, NOW()),
((SELECT id FROM usuarios WHERE email = 'carla.ferreira@email.pt'), '1987-09-12', 'F', 'Psicóloga', 4, NOW()),
((SELECT id FROM usuarios WHERE email = 'luis.rodrigues@email.pt'), '1975-05-18', 'M', 'Comerciante', 10, NOW());

-- Associar formações aos catequistas
INSERT INTO catequista_formacoes (catequista_id, formacao_id, data_conclusao, created_at)
SELECT c.id, f.id, DATE_SUB(CURDATE(), INTERVAL FLOOR(RAND() * 365) DAY), NOW()
FROM catequistas c
CROSS JOIN formacoes f
WHERE f.obrigatoria = TRUE;

-- Inserir Catecúmenos de teste
INSERT INTO catecumenos (nome, data_nascimento, genero, encarregado_nome, encarregado_telefone, encarregado_email, encarregado_relacao, created_at) VALUES
('Sofia Mendes', '2015-04-12', 'F', 'Carlos Mendes', '919123456', 'carlos.mendes@email.pt', 'PAI', NOW()),
('Miguel Pereira', '2014-08-25', 'M', 'Teresa Pereira', '919234567', 'teresa.pereira@email.pt', 'MAE', NOW()),
('Beatriz Alves', '2013-12-03', 'F', 'João Alves', '919345678', 'joao.alves@email.pt', 'PAI', NOW()),
('Tomás Ribeiro', '2016-02-18', 'M', 'Ana Ribeiro', '919456789', 'ana.ribeiro@email.pt', 'MAE', NOW()),
('Mariana Gomes', '2012-06-30', 'F', 'Paulo Gomes', '919567890', 'paulo.gomes@email.pt', 'PAI', NOW()),
('Francisco Lopes', '2011-10-14', 'M', 'Carla Lopes', '919678901', 'carla.lopes@email.pt', 'MAE', NOW()),
('Inês Martins', '2010-03-07', 'F', 'Rui Martins', '919789012', 'rui.martins@email.pt', 'PAI', NOW()),
('Diogo Fernandes', '2009-09-21', 'M', 'Sónia Fernandes', '919890123', 'sonia.fernandes@email.pt', 'MAE', NOW()),
('Leonor Sousa', '2008-01-16', 'F', 'Miguel Sousa', '919901234', 'miguel.sousa@email.pt', 'PAI', NOW()),
('Rodrigo Carvalho', '2007-05-29', 'M', 'Patrícia Carvalho', '919012345', 'patricia.carvalho@email.pt', 'MAE', NOW());

-- Inserir Matrículas para o ano letivo ativo
INSERT INTO matriculas (catecumeno_id, ano_letivo_id, etapa_id, centro_id, data_matricula, estado, created_at)
SELECT 
    c.id,
    (SELECT id FROM anos_letivos WHERE ativo = TRUE),
    CASE 
        WHEN TIMESTAMPDIFF(YEAR, c.data_nascimento, CURDATE()) BETWEEN 4 AND 5 THEN (SELECT id FROM etapas WHERE nome = 'Despertar Religioso')
        WHEN TIMESTAMPDIFF(YEAR, c.data_nascimento, CURDATE()) BETWEEN 8 AND 10 THEN (SELECT id FROM etapas WHERE nome = 'Primeira Comunhão')
        WHEN TIMESTAMPDIFF(YEAR, c.data_nascimento, CURDATE()) BETWEEN 11 AND 13 THEN (SELECT id FROM etapas WHERE nome = 'Perseverança')
        WHEN TIMESTAMPDIFF(YEAR, c.data_nascimento, CURDATE()) BETWEEN 14 AND 16 THEN (SELECT id FROM etapas WHERE nome = 'Confirmação')
        ELSE (SELECT id FROM etapas WHERE nome = 'Jovens')
    END,
    CASE WHEN c.id % 2 = 1 THEN 1 ELSE 2 END, -- Distribuir entre os dois centros
    CURDATE(),
    'ATIVA',
    NOW()
FROM catecumenos c
WHERE c.ativo = TRUE;