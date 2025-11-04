# Database Schema - Sistema de Gestão de Catequese

## Visão Geral

Este documento descreve a estrutura da base de dados do Sistema de Gestão de Catequese, incluindo o rationale para índices, constraints e decisões de design.

## Estrutura de Migrations

### V1 - Core Tables (`V1__Create_core_tables.sql`)
- **Utilizadores, Roles, Permissions**: Sistema de autenticação e autorização
- **Centros, Salas, Horários**: Estrutura física dos centros de catequese
- **Etapas, Anos Letivos**: Estrutura pedagógica

### V2 - Catequese Tables (`V2__Create_catequese_tables.sql`)
- **Sacramentos, Formações**: Elementos específicos da catequese
- **Catecúmenos, Catequistas**: Pessoas envolvidas no processo
- **Matrículas, Turmas**: Organização pedagógica

### V3 - Operational Tables (`V3__Create_operational_tables.sql`)
- **Sessões, Presenças**: Operação diária das turmas
- **Calendário de Sacramentos**: Gestão de cerimónias
- **Logs, Notificações**: Auditoria e comunicação

### V4 - Views and Functions (`V4__Create_views_and_functions.sql`)
- **Views**: Relatórios pré-calculados para performance
- **Functions**: Validações e cálculos reutilizáveis
- **Triggers**: Validações automáticas

### V5-V7 - Seed Data
- Dados iniciais para desenvolvimento e testes

## Índices Estratégicos

### Índices de Performance
```sql
-- Consultas frequentes por centro
INDEX idx_matriculas_centro_etapa_ano (centro_id, etapa_id, ano_letivo_id)
INDEX idx_turmas_centro_etapa_ano (centro_id, etapa_id, ano_letivo_id)

-- Consultas de relatórios
INDEX idx_presencas_sessao (sessao_id)
INDEX idx_presencas_catecumeno (catecumeno_id)

-- Soft delete e auditoria
INDEX idx_*_soft_delete (soft_delete)
INDEX idx_*_created_at (created_at)
```

### Rationale dos Índices

1. **Índices Compostos**: Otimizam consultas que filtram por múltiplas colunas frequentemente usadas em conjunto
2. **Índices de Data**: Essenciais para relatórios temporais e auditoria
3. **Índices de Estado**: Aceleram filtros por registos ativos/inativos
4. **Índices de FK**: Melhoram performance de JOINs

## Constraints Críticas

### Unique Constraints
```sql
-- Evitar duplicações lógicas
uk_salas_centro_nome (centro_id, nome)
uk_turma_centro_sala_horario_ano (centro_id, sala_id, horario_id, ano_letivo_id)
uk_matricula_catecumeno_ano (catecumeno_id, ano_letivo_id)
```

### Check Constraints
```sql
-- Validações de negócio
CHECK (capacidade > 0)
CHECK (idade_minima >= 0)
CHECK (idade_maxima >= idade_minima)
CHECK (hora_inicio < hora_fim)
CHECK (ano_fim = ano_inicio + 1)
```

## Campos de Auditoria

Todas as tabelas críticas incluem:
- `created_at`: Timestamp de criação
- `updated_at`: Timestamp de última atualização
- `created_by`: Utilizador que criou o registo
- `updated_by`: Utilizador que fez a última atualização
- `soft_delete`: Flag para eliminação lógica

## Views Materializadas

### `vw_centro_estatisticas`
Agrega estatísticas por centro para dashboards:
- Total de salas, turmas, catecúmenos
- Capacidade total e média
- Performance: Evita JOINs complexos em tempo real

### `vw_turma_ocupacao`
Calcula ocupação de turmas:
- Percentual de ocupação
- Informações completas da turma
- Performance: Cálculo pré-feito para relatórios

### `vw_catecumeno_presencas`
Taxa de presença por catecúmeno:
- Total de sessões, presenças, faltas
- Taxa percentual
- Performance: Evita agregações complexas

## Funções de Validação

### `validar_idade_etapa(catecumeno_id, etapa_id, data_referencia)`
- Valida se a idade do catecúmeno é compatível com a etapa
- Usada em triggers de matrícula

### `verificar_prerequisitos_sacramento(catecumeno_id, sacramento_id)`
- Verifica se o catecúmeno recebeu os sacramentos anteriores
- Garante sequência correta dos sacramentos

## Triggers de Validação

### `tr_validar_capacidade_turma`
- Impede inscrição em turmas com capacidade esgotada
- Executado antes de INSERT em `turma_catecumenos`

### `tr_validar_idade_matricula`
- Valida idade na matrícula usando função `validar_idade_etapa`
- Executado antes de INSERT em `matriculas`

## Estratégia de Logs

### `audit_logs`
- Regista todas as operações CRUD críticas
- Dados em formato JSON para flexibilidade
- Retenção configurável

### `system_logs`
- Logs técnicos da aplicação
- Níveis: DEBUG, INFO, WARN, ERROR, FATAL
- Categorização por módulo

## Considerações de Performance

1. **Particionamento**: Considerar particionamento de `audit_logs` por data
2. **Archiving**: Estratégia de arquivo para dados históricos
3. **Índices Parciais**: Para colunas com muitos NULLs
4. **Query Cache**: Configurar cache MySQL para views frequentes

## Scripts de Manutenção

### Seed Data (`db/seed/seed_data.sql`)
- Dados completos para desenvolvimento
- Pode ser executado independentemente

### Undo Scripts (`db/undo/undo_migrations.sql`)
- Reverter migrations em caso de problemas
- Usar com extremo cuidado em produção

## Comandos Úteis

```bash
# Executar migrations
mvn -pl backend flyway:migrate

# Executar seed data
mysql -u catequese -p catequese_db < backend/src/main/resources/db/seed/seed_data.sql

# Verificar estado das migrations
mvn -pl backend flyway:info

# Reparar migrations (se necessário)
mvn -pl backend flyway:repair
```

## Monitorização

### Queries Lentas
```sql
-- Identificar queries lentas
SELECT * FROM information_schema.PROCESSLIST 
WHERE COMMAND != 'Sleep' AND TIME > 5;

-- Analisar uso de índices
EXPLAIN SELECT * FROM vw_turma_ocupacao WHERE centro_nome = 'Centro São João';
```

### Estatísticas de Tabelas
```sql
-- Verificar tamanho das tabelas
SELECT 
    table_name,
    ROUND(((data_length + index_length) / 1024 / 1024), 2) AS 'Size (MB)'
FROM information_schema.TABLES 
WHERE table_schema = 'catequese_db'
ORDER BY (data_length + index_length) DESC;
```