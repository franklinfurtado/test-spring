-- =====================================================
-- Sistema de Gestão de Catequese - Operational Tables
-- Migration V3: Tabelas operacionais (presenças, calendário, logs)
-- Data: 2025-02-11
-- =====================================================

-- Tabela de Alocação de Catecúmenos em Turmas
CREATE TABLE turma_catecumenos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    turma_id BIGINT NOT NULL,
    catecumeno_id BIGINT NOT NULL,
    matricula_id BIGINT NOT NULL,
    data_entrada DATE NOT NULL DEFAULT (CURRENT_DATE),
    data_saida DATE NULL,
    motivo_saida ENUM('TRANSFERENCIA', 'DESISTENCIA', 'CONCLUSAO', 'SUSPENSAO', 'OUTRO') NULL,
    observacoes_saida TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    FOREIGN KEY (turma_id) REFERENCES turmas(id) ON DELETE CASCADE,
    FOREIGN KEY (catecumeno_id) REFERENCES catecumenos(id) ON DELETE CASCADE,
    FOREIGN KEY (matricula_id) REFERENCES matriculas(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_turma_catecumeno_ativo (turma_id, catecumeno_id, ativo),
    INDEX idx_turma_catecumenos_turma (turma_id),
    INDEX idx_turma_catecumenos_catecumeno (catecumeno_id),
    INDEX idx_turma_catecumenos_matricula (matricula_id),
    INDEX idx_turma_catecumenos_ativo (ativo),
    INDEX idx_turma_catecumenos_periodo (data_entrada, data_saida)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Sessões de Catequese
CREATE TABLE sessoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    turma_id BIGINT NOT NULL,
    data_sessao DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    tema VARCHAR(200),
    conteudo TEXT,
    material_utilizado TEXT,
    observacoes TEXT,
    estado ENUM('AGENDADA', 'REALIZADA', 'CANCELADA', 'ADIADA') NOT NULL DEFAULT 'AGENDADA',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (turma_id) REFERENCES turmas(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_sessao_turma_data (turma_id, data_sessao),
    INDEX idx_sessoes_turma (turma_id),
    INDEX idx_sessoes_data (data_sessao),
    INDEX idx_sessoes_estado (estado),
    INDEX idx_sessoes_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Presenças
CREATE TABLE presencas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sessao_id BIGINT NOT NULL,
    catecumeno_id BIGINT NOT NULL,
    presente BOOLEAN NOT NULL DEFAULT FALSE,
    justificacao VARCHAR(255),
    observacoes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    FOREIGN KEY (sessao_id) REFERENCES sessoes(id) ON DELETE CASCADE,
    FOREIGN KEY (catecumeno_id) REFERENCES catecumenos(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_presenca_sessao_catecumeno (sessao_id, catecumeno_id),
    INDEX idx_presencas_sessao (sessao_id),
    INDEX idx_presencas_catecumeno (catecumeno_id),
    INDEX idx_presencas_presente (presente),
    INDEX idx_presencas_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Calendário de Sacramentos
CREATE TABLE calendario_sacramentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sacramento_id BIGINT NOT NULL,
    centro_id BIGINT NOT NULL,
    data_prevista DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    local_cerimonia VARCHAR(200) NOT NULL,
    celebrante VARCHAR(100),
    observacoes TEXT,
    estado ENUM('AGENDADO', 'CONFIRMADO', 'REALIZADO', 'CANCELADO', 'ADIADO') NOT NULL DEFAULT 'AGENDADO',
    capacidade_maxima INT DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (sacramento_id) REFERENCES sacramentos(id) ON DELETE CASCADE,
    FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_calendario_sacramento (sacramento_id),
    INDEX idx_calendario_centro (centro_id),
    INDEX idx_calendario_data (data_prevista),
    INDEX idx_calendario_estado (estado),
    INDEX idx_calendario_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Inscrições em Sacramentos
CREATE TABLE sacramento_inscricoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    calendario_sacramento_id BIGINT NOT NULL,
    catecumeno_id BIGINT NOT NULL,
    turma_id BIGINT NOT NULL,
    data_inscricao DATE NOT NULL DEFAULT (CURRENT_DATE),
    estado ENUM('INSCRITO', 'CONFIRMADO', 'PRESENTE', 'AUSENTE', 'CANCELADO') NOT NULL DEFAULT 'INSCRITO',
    observacoes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    FOREIGN KEY (calendario_sacramento_id) REFERENCES calendario_sacramentos(id) ON DELETE CASCADE,
    FOREIGN KEY (catecumeno_id) REFERENCES catecumenos(id) ON DELETE CASCADE,
    FOREIGN KEY (turma_id) REFERENCES turmas(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_inscricao_sacramento_catecumeno (calendario_sacramento_id, catecumeno_id),
    INDEX idx_sacramento_inscricoes_calendario (calendario_sacramento_id),
    INDEX idx_sacramento_inscricoes_catecumeno (catecumeno_id),
    INDEX idx_sacramento_inscricoes_turma (turma_id),
    INDEX idx_sacramento_inscricoes_estado (estado),
    INDEX idx_sacramento_inscricoes_data (data_inscricao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Logs de Auditoria
CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tabela VARCHAR(50) NOT NULL,
    registro_id BIGINT NOT NULL,
    operacao ENUM('INSERT', 'UPDATE', 'DELETE', 'SELECT') NOT NULL,
    dados_anteriores JSON,
    dados_novos JSON,
    usuario_id BIGINT,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_audit_logs_tabela (tabela),
    INDEX idx_audit_logs_registro (registro_id),
    INDEX idx_audit_logs_operacao (operacao),
    INDEX idx_audit_logs_usuario (usuario_id),
    INDEX idx_audit_logs_created_at (created_at),
    INDEX idx_audit_logs_tabela_registro (tabela, registro_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Logs do Sistema
CREATE TABLE system_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nivel ENUM('DEBUG', 'INFO', 'WARN', 'ERROR', 'FATAL') NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    mensagem TEXT NOT NULL,
    detalhes JSON,
    usuario_id BIGINT,
    ip_address VARCHAR(45),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_system_logs_nivel (nivel),
    INDEX idx_system_logs_categoria (categoria),
    INDEX idx_system_logs_usuario (usuario_id),
    INDEX idx_system_logs_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Notificações
CREATE TABLE notificacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    mensagem TEXT NOT NULL,
    tipo ENUM('INFO', 'SUCESSO', 'AVISO', 'ERRO') NOT NULL DEFAULT 'INFO',
    categoria ENUM('SISTEMA', 'MATRICULA', 'TURMA', 'SACRAMENTO', 'PRESENCA', 'OUTRO') NOT NULL DEFAULT 'SISTEMA',
    lida BOOLEAN NOT NULL DEFAULT FALSE,
    data_leitura DATETIME NULL,
    url_acao VARCHAR(500),
    dados_extras JSON,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    INDEX idx_notificacoes_usuario (usuario_id),
    INDEX idx_notificacoes_lida (lida),
    INDEX idx_notificacoes_tipo (tipo),
    INDEX idx_notificacoes_categoria (categoria),
    INDEX idx_notificacoes_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;