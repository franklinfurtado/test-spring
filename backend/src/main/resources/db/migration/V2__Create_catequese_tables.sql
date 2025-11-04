-- =====================================================
-- Sistema de Gestão de Catequese - Catequese Tables
-- Migration V2: Tabelas específicas da catequese
-- Data: 2025-02-11
-- =====================================================

-- Tabela de Sacramentos
CREATE TABLE sacramentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT,
    ordem_sequencial INT NOT NULL UNIQUE,
    cor_hex VARCHAR(7) DEFAULT '#D4A574', -- Para UI
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_sacramentos_ordem (ordem_sequencial),
    INDEX idx_sacramentos_ativo (ativo),
    INDEX idx_sacramentos_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Formações (para catequistas)
CREATE TABLE formacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao TEXT,
    duracao_horas INT NOT NULL DEFAULT 0,
    tipo ENUM('BASICA', 'AVANCADA', 'ESPECIALIZACAO', 'RECICLAGEM') NOT NULL DEFAULT 'BASICA',
    obrigatoria BOOLEAN NOT NULL DEFAULT FALSE,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_formacoes_tipo (tipo),
    INDEX idx_formacoes_obrigatoria (obrigatoria),
    INDEX idx_formacoes_ativa (ativa),
    INDEX idx_formacoes_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Catecúmenos
CREATE TABLE catecumenos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    data_nascimento DATE NOT NULL,
    genero ENUM('M', 'F') NOT NULL,
    morada VARCHAR(255),
    telefone VARCHAR(20),
    email VARCHAR(255),
    encarregado_nome VARCHAR(100) NOT NULL,
    encarregado_telefone VARCHAR(20) NOT NULL,
    encarregado_email VARCHAR(255),
    encarregado_relacao ENUM('PAI', 'MAE', 'AVOS', 'TUTOR', 'OUTRO') NOT NULL DEFAULT 'PAI',
    observacoes TEXT,
    foto_url VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_catecumenos_nome (nome),
    INDEX idx_catecumenos_data_nascimento (data_nascimento),
    INDEX idx_catecumenos_encarregado_nome (encarregado_nome),
    INDEX idx_catecumenos_encarregado_telefone (encarregado_telefone),
    INDEX idx_catecumenos_ativo (ativo),
    INDEX idx_catecumenos_soft_delete (soft_delete),
    INDEX idx_catecumenos_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Catequistas
CREATE TABLE catequistas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE,
    data_nascimento DATE,
    genero ENUM('M', 'F'),
    morada VARCHAR(255),
    profissao VARCHAR(100),
    experiencia_anos INT DEFAULT 0,
    disponibilidade_observacoes TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_catequistas_usuario (usuario_id),
    INDEX idx_catequistas_experiencia (experiencia_anos),
    INDEX idx_catequistas_ativo (ativo),
    INDEX idx_catequistas_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela M2M: Catequista-Formação
CREATE TABLE catequista_formacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    catequista_id BIGINT NOT NULL,
    formacao_id BIGINT NOT NULL,
    data_conclusao DATE NOT NULL,
    certificado_url VARCHAR(500),
    observacoes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    FOREIGN KEY (catequista_id) REFERENCES catequistas(id) ON DELETE CASCADE,
    FOREIGN KEY (formacao_id) REFERENCES formacoes(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_catequista_formacao (catequista_id, formacao_id),
    INDEX idx_catequista_formacoes_catequista (catequista_id),
    INDEX idx_catequista_formacoes_formacao (formacao_id),
    INDEX idx_catequista_formacoes_data (data_conclusao)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Matrículas
CREATE TABLE matriculas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    catecumeno_id BIGINT NOT NULL,
    ano_letivo_id BIGINT NOT NULL,
    etapa_id BIGINT NOT NULL,
    centro_id BIGINT NOT NULL,
    data_matricula DATE NOT NULL DEFAULT (CURRENT_DATE),
    estado ENUM('PENDENTE', 'CONFIRMADA', 'ATIVA', 'SUSPENSA', 'CANCELADA', 'CONCLUIDA') NOT NULL DEFAULT 'PENDENTE',
    valor_inscricao DECIMAL(10,2) DEFAULT 0.00,
    observacoes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (catecumeno_id) REFERENCES catecumenos(id) ON DELETE CASCADE,
    FOREIGN KEY (ano_letivo_id) REFERENCES anos_letivos(id) ON DELETE CASCADE,
    FOREIGN KEY (etapa_id) REFERENCES etapas(id) ON DELETE CASCADE,
    FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_matricula_catecumeno_ano (catecumeno_id, ano_letivo_id),
    INDEX idx_matriculas_catecumeno (catecumeno_id),
    INDEX idx_matriculas_ano_letivo (ano_letivo_id),
    INDEX idx_matriculas_etapa (etapa_id),
    INDEX idx_matriculas_centro (centro_id),
    INDEX idx_matriculas_estado (estado),
    INDEX idx_matriculas_data (data_matricula),
    INDEX idx_matriculas_soft_delete (soft_delete),
    INDEX idx_matriculas_centro_etapa_ano (centro_id, etapa_id, ano_letivo_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Turmas
CREATE TABLE turmas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    centro_id BIGINT NOT NULL,
    sala_id BIGINT NOT NULL,
    horario_id BIGINT NOT NULL,
    etapa_id BIGINT NOT NULL,
    ano_letivo_id BIGINT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    capacidade_maxima INT NOT NULL,
    observacoes TEXT,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE,
    FOREIGN KEY (sala_id) REFERENCES salas(id) ON DELETE CASCADE,
    FOREIGN KEY (horario_id) REFERENCES horarios(id) ON DELETE CASCADE,
    FOREIGN KEY (etapa_id) REFERENCES etapas(id) ON DELETE CASCADE,
    FOREIGN KEY (ano_letivo_id) REFERENCES anos_letivos(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_turma_centro_sala_horario_ano (centro_id, sala_id, horario_id, ano_letivo_id),
    UNIQUE KEY uk_turma_nome_centro_ano (nome, centro_id, ano_letivo_id),
    INDEX idx_turmas_centro (centro_id),
    INDEX idx_turmas_sala (sala_id),
    INDEX idx_turmas_horario (horario_id),
    INDEX idx_turmas_etapa (etapa_id),
    INDEX idx_turmas_ano_letivo (ano_letivo_id),
    INDEX idx_turmas_ativa (ativa),
    INDEX idx_turmas_soft_delete (soft_delete),
    INDEX idx_turmas_centro_etapa_ano (centro_id, etapa_id, ano_letivo_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela M2M: Turma-Catequista
CREATE TABLE turma_catequistas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    turma_id BIGINT NOT NULL,
    catequista_id BIGINT NOT NULL,
    tipo ENUM('PRINCIPAL', 'AUXILIAR', 'SUBSTITUTO') NOT NULL DEFAULT 'PRINCIPAL',
    data_inicio DATE NOT NULL DEFAULT (CURRENT_DATE),
    data_fim DATE NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    FOREIGN KEY (turma_id) REFERENCES turmas(id) ON DELETE CASCADE,
    FOREIGN KEY (catequista_id) REFERENCES catequistas(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_turma_catequista_tipo (turma_id, catequista_id, tipo),
    INDEX idx_turma_catequistas_turma (turma_id),
    INDEX idx_turma_catequistas_catequista (catequista_id),
    INDEX idx_turma_catequistas_tipo (tipo),
    INDEX idx_turma_catequistas_ativo (ativo),
    INDEX idx_turma_catequistas_periodo (data_inicio, data_fim)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela M2M: Catecúmeno-Sacramento (histórico de sacramentos recebidos)
CREATE TABLE catecumeno_sacramentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    catecumeno_id BIGINT NOT NULL,
    sacramento_id BIGINT NOT NULL,
    data_sacramento DATE NOT NULL,
    centro_id BIGINT NOT NULL,
    paroquia VARCHAR(100),
    celebrante VARCHAR(100),
    observacoes TEXT,
    certificado_url VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    FOREIGN KEY (catecumeno_id) REFERENCES catecumenos(id) ON DELETE CASCADE,
    FOREIGN KEY (sacramento_id) REFERENCES sacramentos(id) ON DELETE CASCADE,
    FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_catecumeno_sacramento (catecumeno_id, sacramento_id),
    INDEX idx_catecumeno_sacramentos_catecumeno (catecumeno_id),
    INDEX idx_catecumeno_sacramentos_sacramento (sacramento_id),
    INDEX idx_catecumeno_sacramentos_data (data_sacramento),
    INDEX idx_catecumeno_sacramentos_centro (centro_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;