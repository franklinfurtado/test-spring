-- =====================================================
-- Sistema de Gestão de Catequese - Views and Functions
-- Migration V4: Views materializadas e funções para relatórios
-- Data: 2025-02-11
-- =====================================================

-- View: Estatísticas de Centros
CREATE VIEW vw_centro_estatisticas AS
SELECT 
    c.id,
    c.nome,
    c.ativo,
    COUNT(DISTINCT s.id) as total_salas,
    COUNT(DISTINCT t.id) as total_turmas,
    COUNT(DISTINCT tc.catecumeno_id) as total_catecumenos,
    COUNT(DISTINCT tcat.catequista_id) as total_catequistas,
    COALESCE(SUM(s.capacidade), 0) as capacidade_total,
    COALESCE(AVG(s.capacidade), 0) as capacidade_media
FROM centros c
LEFT JOIN salas s ON c.id = s.centro_id AND s.ativa = TRUE AND s.soft_delete = FALSE
LEFT JOIN turmas t ON c.id = t.centro_id AND t.ativa = TRUE AND t.soft_delete = FALSE
LEFT JOIN turma_catecumenos tc ON t.id = tc.turma_id AND tc.ativo = TRUE
LEFT JOIN turma_catequistas tcat ON t.id = tcat.turma_id AND tcat.ativo = TRUE
WHERE c.soft_delete = FALSE
GROUP BY c.id, c.nome, c.ativo;

-- View: Ocupação de Turmas
CREATE VIEW vw_turma_ocupacao AS
SELECT 
    t.id,
    t.nome,
    t.capacidade_maxima,
    COUNT(tc.catecumeno_id) as catecumenos_inscritos,
    ROUND((COUNT(tc.catecumeno_id) / t.capacidade_maxima) * 100, 2) as percentual_ocupacao,
    c.nome as centro_nome,
    e.nome as etapa_nome,
    s.nome as sala_nome,
    CONCAT(h.dia_semana, ' ', h.hora_inicio, '-', h.hora_fim) as horario_descricao,
    al.ano_inicio,
    al.ano_fim
FROM turmas t
JOIN centros c ON t.centro_id = c.id
JOIN etapas e ON t.etapa_id = e.id
JOIN salas s ON t.sala_id = s.id
JOIN horarios h ON t.horario_id = h.id
JOIN anos_letivos al ON t.ano_letivo_id = al.id
LEFT JOIN turma_catecumenos tc ON t.id = tc.turma_id AND tc.ativo = TRUE
WHERE t.ativa = TRUE AND t.soft_delete = FALSE
GROUP BY t.id, t.nome, t.capacidade_maxima, c.nome, e.nome, s.nome, h.dia_semana, h.hora_inicio, h.hora_fim, al.ano_inicio, al.ano_fim;

-- View: Taxa de Presença por Catecúmeno
CREATE VIEW vw_catecumeno_presencas AS
SELECT 
    cat.id,
    cat.nome,
    t.id as turma_id,
    t.nome as turma_nome,
    COUNT(p.id) as total_sessoes,
    SUM(CASE WHEN p.presente = TRUE THEN 1 ELSE 0 END) as presencas,
    SUM(CASE WHEN p.presente = FALSE THEN 1 ELSE 0 END) as faltas,
    ROUND((SUM(CASE WHEN p.presente = TRUE THEN 1 ELSE 0 END) / COUNT(p.id)) * 100, 2) as taxa_presenca
FROM catecumenos cat
JOIN turma_catecumenos tc ON cat.id = tc.catecumeno_id AND tc.ativo = TRUE
JOIN turmas t ON tc.turma_id = t.id
JOIN sessoes s ON t.id = s.turma_id AND s.estado = 'REALIZADA'
JOIN presencas p ON s.id = p.sessao_id AND cat.id = p.catecumeno_id
WHERE cat.ativo = TRUE AND cat.soft_delete = FALSE
GROUP BY cat.id, cat.nome, t.id, t.nome
HAVING COUNT(p.id) > 0;

-- View: Relatório de Matrículas por Etapa
CREATE VIEW vw_matriculas_por_etapa AS
SELECT 
    e.id as etapa_id,
    e.nome as etapa_nome,
    c.id as centro_id,
    c.nome as centro_nome,
    al.ano_inicio,
    al.ano_fim,
    COUNT(m.id) as total_matriculas,
    SUM(CASE WHEN m.estado = 'PENDENTE' THEN 1 ELSE 0 END) as pendentes,
    SUM(CASE WHEN m.estado = 'CONFIRMADA' THEN 1 ELSE 0 END) as confirmadas,
    SUM(CASE WHEN m.estado = 'ATIVA' THEN 1 ELSE 0 END) as ativas,
    SUM(CASE WHEN m.estado = 'CONCLUIDA' THEN 1 ELSE 0 END) as concluidas,
    SUM(CASE WHEN m.estado = 'CANCELADA' THEN 1 ELSE 0 END) as canceladas
FROM etapas e
CROSS JOIN centros c
CROSS JOIN anos_letivos al
LEFT JOIN matriculas m ON e.id = m.etapa_id 
    AND c.id = m.centro_id 
    AND al.id = m.ano_letivo_id 
    AND m.soft_delete = FALSE
WHERE e.ativa = TRUE AND e.soft_delete = FALSE
    AND c.ativo = TRUE AND c.soft_delete = FALSE
    AND al.soft_delete = FALSE
GROUP BY e.id, e.nome, c.id, c.nome, al.ano_inicio, al.ano_fim;

-- View: Catequistas e suas Formações
CREATE VIEW vw_catequista_formacoes AS
SELECT 
    cat.id as catequista_id,
    u.nome as catequista_nome,
    u.email,
    cat.experiencia_anos,
    COUNT(cf.formacao_id) as total_formacoes,
    GROUP_CONCAT(f.nome ORDER BY cf.data_conclusao DESC SEPARATOR '; ') as formacoes_concluidas,
    MAX(cf.data_conclusao) as ultima_formacao_data
FROM catequistas cat
JOIN usuarios u ON cat.usuario_id = u.id
LEFT JOIN catequista_formacoes cf ON cat.id = cf.catequista_id
LEFT JOIN formacoes f ON cf.formacao_id = f.id AND f.ativa = TRUE
WHERE cat.ativo = TRUE AND cat.soft_delete = FALSE
    AND u.ativo = TRUE AND u.soft_delete = FALSE
GROUP BY cat.id, u.nome, u.email, cat.experiencia_anos;

-- View: Sacramentos por Catecúmeno
CREATE VIEW vw_catecumeno_sacramentos AS
SELECT 
    cat.id as catecumeno_id,
    cat.nome as catecumeno_nome,
    cat.data_nascimento,
    TIMESTAMPDIFF(YEAR, cat.data_nascimento, CURDATE()) as idade_atual,
    COUNT(cs.sacramento_id) as total_sacramentos,
    GROUP_CONCAT(s.nome ORDER BY s.ordem_sequencial SEPARATOR '; ') as sacramentos_recebidos,
    MAX(cs.data_sacramento) as ultimo_sacramento_data
FROM catecumenos cat
LEFT JOIN catecumeno_sacramentos cs ON cat.id = cs.catecumeno_id
LEFT JOIN sacramentos s ON cs.sacramento_id = s.id AND s.ativo = TRUE
WHERE cat.ativo = TRUE AND cat.soft_delete = FALSE
GROUP BY cat.id, cat.nome, cat.data_nascimento;

-- Função: Calcular Idade na Data
DELIMITER //
CREATE FUNCTION calcular_idade(data_nascimento DATE, data_referencia DATE)
RETURNS INT
READS SQL DATA
DETERMINISTIC
BEGIN
    RETURN TIMESTAMPDIFF(YEAR, data_nascimento, data_referencia);
END //
DELIMITER ;

-- Função: Validar Idade para Etapa
DELIMITER //
CREATE FUNCTION validar_idade_etapa(catecumeno_id BIGINT, etapa_id BIGINT, data_referencia DATE)
RETURNS BOOLEAN
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE idade INT;
    DECLARE idade_min INT;
    DECLARE idade_max INT;
    
    SELECT TIMESTAMPDIFF(YEAR, c.data_nascimento, data_referencia)
    INTO idade
    FROM catecumenos c
    WHERE c.id = catecumeno_id;
    
    SELECT e.idade_minima, e.idade_maxima
    INTO idade_min, idade_max
    FROM etapas e
    WHERE e.id = etapa_id;
    
    RETURN (idade >= idade_min AND idade <= idade_max);
END //
DELIMITER ;

-- Função: Verificar Pré-requisitos de Sacramento
DELIMITER //
CREATE FUNCTION verificar_prerequisitos_sacramento(catecumeno_id BIGINT, sacramento_id BIGINT)
RETURNS BOOLEAN
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE ordem_sacramento INT;
    DECLARE sacramentos_anteriores INT;
    
    SELECT s.ordem_sequencial
    INTO ordem_sacramento
    FROM sacramentos s
    WHERE s.id = sacramento_id;
    
    SELECT COUNT(*)
    INTO sacramentos_anteriores
    FROM catecumeno_sacramentos cs
    JOIN sacramentos s ON cs.sacramento_id = s.id
    WHERE cs.catecumeno_id = catecumeno_id
    AND s.ordem_sequencial < ordem_sacramento;
    
    RETURN (sacramentos_anteriores = ordem_sacramento - 1);
END //
DELIMITER ;

-- Trigger: Validar Capacidade da Turma
DELIMITER //
CREATE TRIGGER tr_validar_capacidade_turma
BEFORE INSERT ON turma_catecumenos
FOR EACH ROW
BEGIN
    DECLARE capacidade_atual INT;
    DECLARE capacidade_maxima INT;
    
    SELECT COUNT(*), t.capacidade_maxima
    INTO capacidade_atual, capacidade_maxima
    FROM turma_catecumenos tc
    JOIN turmas t ON tc.turma_id = t.id
    WHERE tc.turma_id = NEW.turma_id AND tc.ativo = TRUE
    GROUP BY t.capacidade_maxima;
    
    IF capacidade_atual >= capacidade_maxima THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Capacidade máxima da turma excedida';
    END IF;
END //
DELIMITER ;

-- Trigger: Validar Idade na Matrícula
DELIMITER //
CREATE TRIGGER tr_validar_idade_matricula
BEFORE INSERT ON matriculas
FOR EACH ROW
BEGIN
    DECLARE idade_valida BOOLEAN;
    
    SELECT validar_idade_etapa(NEW.catecumeno_id, NEW.etapa_id, NEW.data_matricula)
    INTO idade_valida;
    
    IF NOT idade_valida THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = 'Idade do catecúmeno não compatível com a etapa selecionada';
    END IF;
END //
DELIMITER ;

-- Trigger: Atualizar Timestamps
DELIMITER //
CREATE TRIGGER tr_update_timestamps_usuarios
BEFORE UPDATE ON usuarios
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END //
DELIMITER ;