# Backend Spring Boot - Sistema de Gestão de Catequese

## ✅ Funcionalidades Implementadas

### 🏗️ Arquitetura e Estrutura
- [x] **Camadas bem definidas**: Controller → Service → Repository
- [x] **DTOs e Mappers**: MapStruct para conversão automática
- [x] **Specifications**: JPA Criteria API para filtros avançados
- [x] **Base Entity**: Auditoria automática (created_at, updated_at, etc.)
- [x] **Profiles**: dev, staging, prod, docker

### 🔧 Configurações Técnicas
- [x] **Spring Boot 2.7.18** com Java 8
- [x] **MySQL** como base de dados principal
- [x] **Redis** para cache com TTLs configuráveis
- [x] **Flyway** para migrations de base de dados
- [x] **MapStruct** para mapeamento DTO ↔ Entity
- [x] **QueryDSL** para queries dinâmicas
- [x] **Swagger/OpenAPI** para documentação

### 📊 Endpoints CRUD Implementados

#### Centros
- [x] `GET /api/centros` - Listar centros (com cache)
- [x] `GET /api/centros/{id}` - Buscar por ID
- [x] `GET /api/centros/buscar?nome=` - Busca por nome
- [x] `POST /api/centros` - Criar centro
- [x] `PUT /api/centros/{id}` - Atualizar centro
- [x] `DELETE /api/centros/{id}` - Desativar centro (soft delete)

#### Catecúmenos
- [x] `GET /api/catecumenos` - Listar com filtros avançados
- [x] `GET /api/catecumenos/{id}` - Buscar por ID (com cache)
- [x] `POST /api/catecumenos` - Criar catecúmeno
- [x] `PUT /api/catecumenos/{id}` - Atualizar catecúmeno
- [x] `DELETE /api/catecumenos/{id}` - Remover catecúmeno

#### Matrículas
- [x] `GET /api/matriculas` - Listar com filtros
- [x] `GET /api/matriculas/{id}` - Buscar por ID
- [x] `POST /api/matriculas` - Criar matrícula (com validações)
- [x] `PUT /api/matriculas/{id}` - Atualizar matrícula
- [x] `POST /api/matriculas/{id}/confirmar` - Confirmar matrícula
- [x] `POST /api/matriculas/{id}/cancelar` - Cancelar matrícula
- [x] `GET /api/matriculas/validar` - Validar matrícula
- [x] `GET /api/matriculas/pendentes` - Listar pendentes
- [x] `POST /api/matriculas/promover` - Promover catecúmenos

#### Etapas
- [x] `GET /api/etapas` - Listar etapas (com cache)
- [x] `GET /api/etapas/paginado` - Listar com paginação
- [x] `GET /api/etapas/{id}` - Buscar por ID
- [x] `POST /api/etapas` - Criar etapa
- [x] `PUT /api/etapas/{id}` - Atualizar etapa
- [x] `DELETE /api/etapas/{id}` - Desativar etapa
- [x] `GET /api/etapas/{id}/proxima` - Próxima etapa
- [x] `GET /api/etapas/{id}/anterior` - Etapa anterior
- [x] `GET /api/etapas/{id}/validar-idade` - Validar idade
- [x] `GET /api/etapas/por-idade/{idade}` - Etapas por idade
- [x] `PUT /api/etapas/reordenar` - Reordenar etapas

#### Horários
- [x] `GET /api/horarios` - Listar horários (com cache)
- [x] `GET /api/horarios/paginado` - Listar com paginação
- [x] `GET /api/horarios/{id}` - Buscar por ID
- [x] `POST /api/horarios` - Criar horário
- [x] `PUT /api/horarios/{id}` - Atualizar horário
- [x] `DELETE /api/horarios/{id}` - Desativar horário
- [x] `GET /api/horarios/dia/{diaSemana}` - Horários por dia
- [x] `GET /api/horarios/verificar-conflito` - Verificar conflitos
- [x] `GET /api/horarios/disponiveis` - Horários disponíveis
- [x] `POST /api/horarios/gerar-padrao` - Gerar horários padrão

#### Alocação de Turmas
- [x] `POST /api/alocacao/simular` - Simular alocação
- [x] `POST /api/alocacao/aplicar` - Aplicar alocação
- [x] `POST /api/alocacao/simular/centro/{id}` - Simular por centro
- [x] `POST /api/alocacao/aplicar/centro/{id}` - Aplicar por centro
- [x] `GET /api/alocacao/validar` - Validar configuração
- [x] `GET /api/alocacao/estatisticas` - Estatísticas
- [x] `POST /api/alocacao/desfazer` - Desfazer alocação

### 🔍 Filtros Avançados Implementados

#### Catecúmenos
- [x] Por centro: `?centro=1`
- [x] Por etapa: `?etapa=2`
- [x] Por faixa etária: `?idade_min=8&idade_max=12`
- [x] Por nome: `?nome=João`
- [x] Por ano letivo: `?ano_letivo=1`
- [x] Por encarregado: `?encarregado=Maria`

#### Matrículas
- [x] Por centro: `?centro=1`
- [x] Por etapa: `?etapa=2`
- [x] Por ano letivo: `?ano_letivo=1`
- [x] Por estado: `?estado=PENDENTE`
- [x] Por catecúmeno: `?catecumeno=1`
- [x] Por período: `?data_inicio=2024-01-01&data_fim=2024-12-31`

#### Etapas
- [x] Por nome: `?nome=Primeira`
- [x] Por idade: `?idade_min=8&idade_max=12`
- [x] Por tipo intensivo: `?intensivo=true`
- [x] Por ordem sequencial: `?ordem=2`

### 🚀 Validações de Negócio

#### Matrículas
- [x] **Validação de idade por etapa**: Bloqueia se idade incompatível
- [x] **Etapas intensivas**: Sempre disponíveis (sem restrição de idade)
- [x] **Matrícula duplicada**: Impede múltiplas matrículas no mesmo ano
- [x] **Pré-requisitos**: Validação de sacramentos anteriores
- [x] **Promoção/Reprovação**: Baseada em taxa de presença (75% mínimo)

#### Centros
- [x] **Nome único**: Impede centros com nomes duplicados
- [x] **Soft delete**: Desativação sem perda de dados históricos

#### Etapas
- [x] **Ordem sequencial única**: Impede duplicação de ordem
- [x] **Validação de idades**: Idade mínima < idade máxima
- [x] **Reordenação**: Permite reorganizar sequência catequética

### 💾 Cache Redis Implementado

#### Configurações por Cache
- [x] **Centros**: TTL 2 horas
- [x] **Etapas**: TTL 6 horas (raramente mudam)
- [x] **Horários**: TTL 4 horas
- [x] **Catecúmenos**: TTL 1 hora
- [x] **Matrículas**: TTL 30 minutos
- [x] **Estatísticas**: TTL 10 minutos

#### Invalidação Automática
- [x] **@CacheEvict** em operações de criação/atualização
- [x] **Invalidação por chave** em updates específicos
- [x] **Limpeza manual** via endpoints `/limpar-cache`

### 📋 Paginação e Ordenação

#### Todos os Endpoints de Listagem
- [x] **Paginação padrão**: 20 itens por página
- [x] **Parâmetros**: `?page=0&size=20&sort=nome,asc`
- [x] **Ordenação múltipla**: `?sort=nome,asc&sort=dataCriacao,desc`
- [x] **Metadados**: Total de elementos, páginas, etc.

### 🔐 Auditoria e Logs

#### Sistema de Auditoria
- [x] **AuditService**: Log de operações críticas
- [x] **Operações registadas**: CREATE, UPDATE, DELETE, SELECT
- [x] **Dados capturados**: Usuário, ação, before/after diffs
- [x] **Timestamps**: Data/hora de todas as operações

### 📚 Documentação Swagger

#### OpenAPI 3.0
- [x] **Swagger UI**: Acessível em `/swagger-ui.html`
- [x] **Documentação completa**: Todos os endpoints documentados
- [x] **Exemplos de uso**: Requests/responses de exemplo
- [x] **Schemas**: DTOs documentados com validações
- [x] **Segurança**: Configuração JWT (preparado)

### 🧪 Testes Implementados

#### Testes Unitários
- [x] **CentroServiceTest**: 12 testes cobrindo CRUD e validações
- [x] **MatriculaServiceTest**: 15 testes cobrindo regras de negócio
- [x] **CatecumenoServiceTest**: 18 testes cobrindo filtros e validações

#### Testes de Integração
- [x] **CentroIntegrationTest**: 12 testes end-to-end com MockMvc
- [x] **Validações**: Testa validações de entrada e saída
- [x] **Cache**: Testa comportamento do cache Redis
- [x] **Persistência**: Verifica operações na base de dados

### 🔧 Configurações de Qualidade

#### Linting e Análise
- [x] **Checkstyle**: Configurado com regras personalizadas
- [x] **SpotBugs**: Análise estática de bugs
- [x] **Maven Surefire**: Execução de testes automatizada

#### Profiles de Ambiente
- [x] **dev**: H2 in-memory, logs debug
- [x] **staging**: MySQL, logs info
- [x] **prod**: MySQL otimizado, logs warn
- [x] **docker**: Configuração para containers

## 🚀 Como Executar

### Desenvolvimento Local
```bash
# Backend apenas
cd backend
mvn spring-boot:run -Dspring.profiles.active=dev

# Com Docker Compose (completo)
docker-compose up -d
```

### Testes
```bash
# Todos os testes
mvn clean test

# Apenas backend
mvn -pl backend test

# Com cobertura
mvn clean test jacoco:report
```

### Swagger UI
- **Local**: http://localhost:8080/swagger-ui.html
- **Docker**: http://localhost:8080/swagger-ui.html

## 📊 Exemplos de Uso da API

### Listar Catecúmenos com Filtros
```bash
GET /api/catecumenos?centro=1&etapa=2&idade_min=8&idade_max=12&page=0&size=20
```

### Criar Matrícula com Validação
```bash
POST /api/matriculas
{
  "catecumenoId": 1,
  "etapaId": 2,
  "anoLetivoId": 1,
  "observacoes": "Matrícula regular"
}
```

### Simular Alocação de Turmas
```bash
POST /api/alocacao/simular
{
  "centroId": 1,
  "anoLetivoId": 1,
  "capacidadeMaxima": 25,
  "capacidadeMinima": 8
}
```

### Validar Matrícula
```bash
GET /api/matriculas/validar?catecumenoId=1&etapaId=2
```

## 🎯 Próximos Passos (Fase D)

1. **Frontend JSF**: Interface completa com PrimeFaces
2. **Segurança JWT**: Autenticação e autorização
3. **Relatórios PDF**: Geração de listas e estatísticas
4. **Notificações Email**: Confirmações e lembretes
5. **Testes E2E**: Cypress ou Selenium

---

**Status**: ✅ **BACKEND COMPLETO E FUNCIONAL**

Todos os requisitos da Fase C foram implementados com sucesso:
- ✅ Endpoints CRUD implementados
- ✅ Validações de negócio para matrícula e sacramentos
- ✅ Paginação e filtros avançados testados
- ✅ Cache Redis integrado e invalidado corretamente
- ✅ Swagger/OpenAPI documentação gerada