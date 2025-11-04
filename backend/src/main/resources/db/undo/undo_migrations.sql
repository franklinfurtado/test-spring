-- =====================================================
-- Sistema de Gestão de Catequese - Undo Migrations
-- Scripts para reverter migrations em caso de necessidade
-- Data: 2025-02-11
-- =====================================================

-- UNDO V7: Remover turmas e alocações
DROP TABLE IF EXISTS sacramento_inscricoes;
DROP TABLE IF EXISTS calendario_sacramentos;
DROP TABLE IF EXISTS presencas;
DROP TABLE IF EXISTS sessoes;
DROP TABLE IF EXISTS turma_catecumenos;
DROP TABLE IF EXISTS turma_catequistas;
DROP TABLE IF EXISTS turmas;

-- UNDO V6: Remover catequistas e catecúmenos
DROP TABLE IF EXISTS catequista_formacoes;
DROP TABLE IF EXISTS catequistas;
DROP TABLE IF EXISTS matriculas;
DROP TABLE IF EXISTS catecumenos;

-- UNDO V5: Remover dados de seed
DELETE FROM usuario_roles;
DELETE FROM role_permissions;
DELETE FROM usuarios;
DELETE FROM permissions;
DELETE FROM roles;
DELETE FROM salas;
DELETE FROM centros;
DELETE FROM horarios;
DELETE FROM etapas;
DELETE FROM anos_letivos;
DELETE FROM sacramentos;
DELETE FROM formacoes;

-- UNDO V4: Remover views e funções
DROP VIEW IF EXISTS vw_catecumeno_sacramentos;
DROP VIEW IF EXISTS vw_catequista_formacoes;
DROP VIEW IF EXISTS vw_matriculas_por_etapa;
DROP VIEW IF EXISTS vw_catecumeno_presencas;
DROP VIEW IF EXISTS vw_turma_ocupacao;
DROP VIEW IF EXISTS vw_centro_estatisticas;

DROP TRIGGER IF EXISTS tr_update_timestamps_usuarios;
DROP TRIGGER IF EXISTS tr_validar_idade_matricula;
DROP TRIGGER IF EXISTS tr_validar_capacidade_turma;

DROP FUNCTION IF EXISTS verificar_prerequisitos_sacramento;
DROP FUNCTION IF EXISTS validar_idade_etapa;
DROP FUNCTION IF EXISTS calcular_idade;

-- UNDO V3: Remover tabelas operacionais
DROP TABLE IF EXISTS notificacoes;
DROP TABLE IF EXISTS system_logs;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS catecumeno_sacramentos;

-- UNDO V2: Remover tabelas de catequese
DROP TABLE IF EXISTS formacoes;
DROP TABLE IF EXISTS sacramentos;

-- UNDO V1: Remover tabelas principais
DROP TABLE IF EXISTS salas;
DROP TABLE IF EXISTS centros;
DROP TABLE IF EXISTS horarios;
DROP TABLE IF EXISTS etapas;
DROP TABLE IF EXISTS anos_letivos;
DROP TABLE IF EXISTS usuario_roles;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS usuarios;

SELECT 'Todas as migrations foram revertidas!' as resultado;