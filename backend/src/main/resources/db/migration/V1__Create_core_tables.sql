-- =====================================================
-- Sistema de Gestão de Catequese - Core Tables
-- Migration V1: Tabelas principais do sistema
-- Data: 2025-02-11
-- =====================================================

-- Tabela de Utilizadores (base para autenticação)
CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    ultimo_login DATETIME,
    
    INDEX idx_usuarios_email (email),
    INDEX idx_usuarios_ativo (ativo),
    INDEX idx_usuarios_soft_delete (soft_delete),
    INDEX idx_usuarios_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Roles (perfis de utilizador)
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    descricao VARCHAR(255),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    INDEX idx_roles_nome (nome),
    INDEX idx_roles_ativo (ativo),
    INDEX idx_roles_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Permissões
CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    descricao VARCHAR(255),
    recurso VARCHAR(50) NOT NULL,
    acao VARCHAR(50) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    INDEX idx_permissions_nome (nome),
    INDEX idx_permissions_recurso (recurso),
    INDEX idx_permissions_acao (acao),
    INDEX idx_permissions_ativo (ativo),
    INDEX idx_permissions_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela M2M: Usuario-Role
CREATE TABLE usuario_roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    centro_id BIGINT NULL, -- Para roles específicos de centro
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    UNIQUE KEY uk_usuario_role_centro (usuario_id, role_id, centro_id),
    INDEX idx_usuario_roles_usuario (usuario_id),
    INDEX idx_usuario_roles_role (role_id),
    INDEX idx_usuario_roles_centro (centro_id),
    INDEX idx_usuario_roles_ativo (ativo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela M2M: Role-Permission
CREATE TABLE role_permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE,
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    INDEX idx_role_permissions_role (role_id),
    INDEX idx_role_permissions_permission (permission_id),
    INDEX idx_role_permissions_ativo (ativo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Centros de Catequese
CREATE TABLE centros (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    morada VARCHAR(255),
    telefone VARCHAR(20),
    email VARCHAR(255),
    coordenador_id BIGINT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (coordenador_id) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_centros_coordenador (coordenador_id),
    INDEX idx_centros_ativo (ativo),
    INDEX idx_centros_nome (nome),
    INDEX idx_centros_soft_delete (soft_delete),
    INDEX idx_centros_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Salas
CREATE TABLE salas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    centro_id BIGINT NOT NULL,
    nome VARCHAR(50) NOT NULL,
    capacidade INT NOT NULL CHECK (capacidade > 0),
    observacoes TEXT,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE,
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    UNIQUE KEY uk_salas_centro_nome (centro_id, nome),
    INDEX idx_salas_centro (centro_id),
    INDEX idx_salas_ativa (ativa),
    INDEX idx_salas_capacidade (capacidade),
    INDEX idx_salas_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Horários
CREATE TABLE horarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dia_semana ENUM('SEGUNDA', 'TERCA', 'QUARTA', 'QUINTA', 'SEXTA', 'SABADO', 'DOMINGO') NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fim TIME NOT NULL,
    descricao VARCHAR(100),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    CHECK (hora_inicio < hora_fim),
    UNIQUE KEY uk_horarios_dia_periodo (dia_semana, hora_inicio, hora_fim),
    INDEX idx_horarios_dia (dia_semana),
    INDEX idx_horarios_periodo (hora_inicio, hora_fim),
    INDEX idx_horarios_ativo (ativo),
    INDEX idx_horarios_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Etapas Catequéticas
CREATE TABLE etapas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    idade_minima INT NOT NULL CHECK (idade_minima >= 0),
    idade_maxima INT NOT NULL CHECK (idade_maxima >= idade_minima),
    ordem_sequencial INT NOT NULL UNIQUE,
    descricao TEXT,
    cor_hex VARCHAR(7) DEFAULT '#4A5FAD', -- Para UI
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    INDEX idx_etapas_ordem (ordem_sequencial),
    INDEX idx_etapas_ativa (ativa),
    INDEX idx_etapas_idade (idade_minima, idade_maxima),
    INDEX idx_etapas_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabela de Anos Letivos
CREATE TABLE anos_letivos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ano_inicio INT NOT NULL,
    ano_fim INT NOT NULL,
    descricao VARCHAR(100),
    ativo BOOLEAN NOT NULL DEFAULT FALSE, -- Apenas um ativo por vez
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    soft_delete BOOLEAN NOT NULL DEFAULT FALSE,
    
    FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL,
    CHECK (ano_fim = ano_inicio + 1),
    UNIQUE KEY uk_anos_letivos_periodo (ano_inicio, ano_fim),
    INDEX idx_anos_letivos_ativo (ativo),
    INDEX idx_anos_letivos_periodo (ano_inicio, ano_fim),
    INDEX idx_anos_letivos_soft_delete (soft_delete)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Adicionar FKs para usuario_roles após criação da tabela centros
ALTER TABLE usuario_roles 
ADD CONSTRAINT fk_usuario_roles_centro 
FOREIGN KEY (centro_id) REFERENCES centros(id) ON DELETE CASCADE;

-- Adicionar FKs para usuarios (self-reference)
ALTER TABLE usuarios 
ADD CONSTRAINT fk_usuarios_created_by 
FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL;

ALTER TABLE usuarios 
ADD CONSTRAINT fk_usuarios_updated_by 
FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL;

-- Adicionar FKs para roles (self-reference)
ALTER TABLE roles 
ADD CONSTRAINT fk_roles_created_by 
FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL;

ALTER TABLE roles 
ADD CONSTRAINT fk_roles_updated_by 
FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL;

-- Adicionar FKs para permissions (self-reference)
ALTER TABLE permissions 
ADD CONSTRAINT fk_permissions_created_by 
FOREIGN KEY (created_by) REFERENCES usuarios(id) ON DELETE SET NULL;

ALTER TABLE permissions 
ADD CONSTRAINT fk_permissions_updated_by 
FOREIGN KEY (updated_by) REFERENCES usuarios(id) ON DELETE SET NULL;