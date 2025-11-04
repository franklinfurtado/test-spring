-- =====================================================
-- Sistema de Gestão de Catequese - Seed Data
-- Migration V5: Dados iniciais para desenvolvimento e testes
-- Data: 2025-02-11
-- =====================================================

-- Inserir Roles base
INSERT INTO roles (nome, descricao, created_at) VALUES
('ADMIN', 'Administrador do sistema com acesso total', NOW()),
('COORDENADOR', 'Coordenador de centro com acesso à gestão do seu centro', NOW()),
('CATEQUISTA', 'Catequista com acesso às suas turmas', NOW()),
('SECRETARIA', 'Secretária com acesso a matrículas e consultas', NOW());

-- Inserir Permissões base
INSERT INTO permissions (nome, descricao, recurso, acao, created_at) VALUES
('CENTRO_CREATE', 'Criar centros', 'CENTRO', 'CREATE', NOW()),
('CENTRO_READ', 'Visualizar centros', 'CENTRO', 'READ', NOW()),
('CENTRO_UPDATE', 'Atualizar centros', 'CENTRO', 'UPDATE', NOW()),
('CENTRO_DELETE', 'Eliminar centros', 'CENTRO', 'DELETE', NOW()),
('CATECUMENO_CREATE', 'Criar catecúmenos', 'CATECUMENO', 'CREATE', NOW()),
('CATECUMENO_READ', 'Visualizar catecúmenos', 'CATECUMENO', 'READ', NOW()),
('CATECUMENO_UPDATE', 'Atualizar catecúmenos', 'CATECUMENO', 'UPDATE', NOW()),
('TURMA_CREATE', 'Criar turmas', 'TURMA', 'CREATE', NOW()),
('TURMA_READ', 'Visualizar turmas', 'TURMA', 'READ', NOW()),
('TURMA_UPDATE', 'Atualizar turmas', 'TURMA', 'UPDATE', NOW()),
('PRESENCA_CREATE', 'Marcar presenças', 'PRESENCA', 'CREATE', NOW()),
('PRESENCA_READ', 'Visualizar presenças', 'PRESENCA', 'READ', NOW()),
('RELATORIO_READ', 'Visualizar relatórios', 'RELATORIO', 'READ', NOW());

-- Associar permissões aos roles
INSERT INTO role_permissions (role_id, permission_id, created_at) 
SELECT r.id, p.id, NOW()
FROM roles r, permissions p 
WHERE r.nome = 'ADMIN'; -- Admin tem todas as permissões

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.nome = 'COORDENADOR' 
AND p.nome IN ('CENTRO_READ', 'CENTRO_UPDATE', 'CATECUMENO_CREATE', 'CATECUMENO_READ', 'CATECUMENO_UPDATE', 
               'TURMA_CREATE', 'TURMA_READ', 'TURMA_UPDATE', 'RELATORIO_READ');

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.nome = 'CATEQUISTA' 
AND p.nome IN ('TURMA_READ', 'PRESENCA_CREATE', 'PRESENCA_READ', 'CATECUMENO_READ');

INSERT INTO role_permissions (role_id, permission_id, created_at)
SELECT r.id, p.id, NOW()
FROM roles r, permissions p
WHERE r.nome = 'SECRETARIA' 
AND p.nome IN ('CATECUMENO_CREATE', 'CATECUMENO_READ', 'CATECUMENO_UPDATE', 'TURMA_READ');

-- Inserir Anos Letivos
INSERT INTO anos_letivos (ano_inicio, ano_fim, descricao, ativo, created_at) VALUES
(2023, 2024, 'Ano Letivo 2023/2024', FALSE, NOW()),
(2024, 2025, 'Ano Letivo 2024/2025', TRUE, NOW());

-- Inserir Etapas Catequéticas
INSERT INTO etapas (nome, idade_minima, idade_maxima, ordem_sequencial, descricao, cor_hex, created_at) VALUES
('Despertar Religioso', 4, 5, 1, 'Primeira etapa de iniciação cristã para crianças pequenas', '#FFB6C1', NOW()),
('Primeira Comunhão', 8, 10, 2, 'Preparação para receber a Primeira Comunhão', '#87CEEB', NOW()),
('Perseverança', 11, 13, 3, 'Continuação da formação cristã após Primeira Comunhão', '#98FB98', NOW()),
('Confirmação', 14, 16, 4, 'Preparação para o Sacramento da Confirmação', '#DDA0DD', NOW()),
('Jovens', 17, 25, 5, 'Catequese para jovens adultos', '#F0E68C', NOW());-- Inser
ir Sacramentos
INSERT INTO sacramentos (nome, descricao, ordem_sequencial, cor_hex, created_at) VALUES
('Batismo', 'Sacramento de iniciação cristã', 1, '#E6E6FA', NOW()),
('Primeira Comunhão', 'Primeira recepção da Eucaristia', 2, '#F0F8FF', NOW()),
('Confirmação', 'Sacramento de confirmação da fé', 3, '#FFF8DC', NOW());

-- Inserir Formações para Catequistas
INSERT INTO formacoes (nome, descricao, duracao_horas, tipo, obrigatoria, created_at) VALUES
('Formação Básica de Catequistas', 'Formação inicial obrigatória para todos os catequistas', 40, 'BASICA', TRUE, NOW()),
('Pedagogia Catequética', 'Métodos pedagógicos aplicados à catequese', 20, 'AVANCADA', FALSE, NOW()),
('Psicologia Infantil', 'Compreensão do desenvolvimento psicológico das crianças', 16, 'ESPECIALIZACAO', FALSE, NOW()),
('Reciclagem Anual', 'Atualização anual obrigatória', 8, 'RECICLAGEM', TRUE, NOW());

-- Inserir Horários padrão
INSERT INTO horarios (dia_semana, hora_inicio, hora_fim, descricao, created_at) VALUES
('SABADO', '09:00:00', '10:00:00', 'Sábado manhã - 1º período', NOW()),
('SABADO', '10:15:00', '11:15:00', 'Sábado manhã - 2º período', NOW()),
('SABADO', '11:30:00', '12:30:00', 'Sábado manhã - 3º período', NOW()),
('DOMINGO', '16:00:00', '17:00:00', 'Domingo tarde - 1º período', NOW());

-- Inserir Utilizador Administrador
INSERT INTO usuarios (email, password_hash, nome, telefone, created_at) VALUES 
('admin@catequese.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Administrador Sistema', '912345678', NOW());

-- Associar role de admin ao utilizador
INSERT INTO usuario_roles (usuario_id, role_id, created_at) 
SELECT u.id, r.id, NOW()
FROM usuarios u, roles r 
WHERE u.email = 'admin@catequese.pt' AND r.nome = 'ADMIN';

-- Inserir Centros de teste
INSERT INTO centros (nome, morada, telefone, email, coordenador_id, created_at) VALUES
('Centro São João Baptista', 'Rua da Igreja, 123, 1000-001 Lisboa', '213456789', 'saojoao@paroquia.pt', 1, NOW()),
('Centro Nossa Senhora de Fátima', 'Avenida da Paz, 456, 2000-002 Porto', '223456789', 'fatima@paroquia.pt', 1, NOW());

-- Inserir Salas para os centros
INSERT INTO salas (centro_id, nome, capacidade, observacoes, created_at) VALUES
(1, 'Sala São José', 25, 'Sala principal com projetor', NOW()),
(1, 'Sala Santa Teresa', 20, 'Sala pequena para grupos menores', NOW()),
(2, 'Sala São Francisco', 30, 'Sala ampla com boa iluminação', NOW()),
(2, 'Sala Santa Clara', 15, 'Sala íntima para catequese personalizada', NOW());

-- Inserir Utilizadores Catequistas
INSERT INTO usuarios (email, password_hash, nome, telefone, created_at) VALUES 
('maria.silva@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Maria Silva', '913456789', NOW()),
('joao.santos@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'João Santos', '914567890', NOW()),
('ana.costa@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Ana Costa', '915678901', NOW()),
('pedro.oliveira@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Pedro Oliveira', '916789012', NOW()),
('carla.ferreira@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Carla Ferreira', '917890123', NOW()),
('luis.rodrigues@email.pt', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cNQbRV5Em5mWMi', 'Luís Rodrigues', '918901234', NOW());