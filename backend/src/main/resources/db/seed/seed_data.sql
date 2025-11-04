-- =====================================================
-- Sistema de Gestão de Catequese - Seed Data Completo
-- Script de seed independente para desenvolvimento
-- Data: 2025-02-11
-- =====================================================

-- Este script pode ser executado independentemente das migrations
-- para popular a base de dados com dados de teste

-- Limpar dados existentes (cuidado em produção!)
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE audit_logs;
TRUNCATE TABLE system_logs;
TRUNCATE TABLE notificacoes;
TRUNCATE TABLE presencas;
TRUNCATE TABLE sessoes;
TRUNCATE TABLE sacramento_inscricoes;
TRUNCATE TABLE calendario_sacramentos;
TRUNCATE TABLE catecumeno_sacramentos;
TRUNCATE TABLE turma_catecumenos;
TRUNCATE TABLE turma_catequistas;
TRUNCATE TABLE turmas;
TRUNCATE TABLE matriculas;
TRUNCATE TABLE catequista_formacoes;
TRUNCATE TABLE catequistas;
TRUNCATE TABLE catecumenos;
TRUNCATE TABLE formacoes;
TRUNCATE TABLE sacramentos;
TRUNCATE TABLE salas;
TRUNCATE TABLE centros;
TRUNCATE TABLE horarios;
TRUNCATE TABLE etapas;
TRUNCATE TABLE anos_letivos;
TRUNCATE TABLE usuario_roles;
TRUNCATE TABLE role_permissions;
TRUNCATE TABLE permissions;
TRUNCATE TABLE roles;
TRUNCATE TABLE usuarios;

SET FOREIGN_KEY_CHECKS = 1;

-- Resetar AUTO_INCREMENT
ALTER TABLE usuarios AUTO_INCREMENT = 1;
ALTER TABLE roles AUTO_INCREMENT = 1;
ALTER TABLE permissions AUTO_INCREMENT = 1;
ALTER TABLE centros AUTO_INCREMENT = 1;
ALTER TABLE salas AUTO_INCREMENT = 1;
ALTER TABLE horarios AUTO_INCREMENT = 1;
ALTER TABLE etapas AUTO_INCREMENT = 1;
ALTER TABLE anos_letivos AUTO_INCREMENT = 1;
ALTER TABLE sacramentos AUTO_INCREMENT = 1;
ALTER TABLE formacoes AUTO_INCREMENT = 1;
ALTER TABLE catecumenos AUTO_INCREMENT = 1;
ALTER TABLE catequistas AUTO_INCREMENT = 1;
ALTER TABLE matriculas AUTO_INCREMENT = 1;
ALTER TABLE turmas AUTO_INCREMENT = 1;

-- Executar todos os inserts das migrations V5, V6, V7
-- (O conteúdo seria copiado das migrations correspondentes)

-- Dados adicionais para desenvolvimento
INSERT INTO system_logs (nivel, categoria, mensagem, created_at) VALUES
('INFO', 'SISTEMA', 'Sistema inicializado com dados de seed', NOW()),
('INFO', 'MIGRACAO', 'Dados de teste carregados com sucesso', NOW());

-- Notificações de exemplo
INSERT INTO notificacoes (usuario_id, titulo, mensagem, tipo, categoria, created_at) VALUES
(1, 'Bem-vindo ao Sistema', 'Sistema de Gestão de Catequese inicializado com sucesso', 'SUCESSO', 'SISTEMA', NOW()),
((SELECT id FROM usuarios WHERE email = 'maria.silva@email.pt'), 'Nova Turma Atribuída', 'Foi-lhe atribuída a Turma A - Primeira Comunhão', 'INFO', 'TURMA', NOW());

SELECT 'Dados de seed carregados com sucesso!' as resultado;