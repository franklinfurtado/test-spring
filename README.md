# Sistema de Gestão de Catequese

Plataforma web que automatiza matrículas, turmas e sacramentos em múltiplos centros de catequese, eliminando erros manuais e poupando 70% do tempo administrativo.

## Stack Tecnológico

- **Backend**: Java 8 + Spring Boot + Maven
- **Frontend**: JSF + PrimeFaces + Maven webapp
- **Database**: MySQL 8.0
- **Cache**: Redis
- **Orquestração**: Docker Compose
- **Linter/Formatter**: Checkstyle + SpotBugs
- **CI**: GitHub Actions

## Estrutura do Projeto

```
gestao-catequese/
├── backend/                 # API REST Spring Boot
├── frontend-jsf/           # Aplicação JSF + PrimeFaces
├── docker-compose.yml      # Orquestração de serviços
├── .github/workflows/      # CI/CD pipelines
└── docs/                   # Documentação do projeto
```

## Instalação e Execução

### Pré-requisitos

- Docker e Docker Compose
- Java 8+ (para desenvolvimento local)
- Maven 3.6+

### Passos para executar

1. **Clonar o repositório**
```bash
git clone <repository-url>
cd gestao-catequese
```

2. **Executar com Docker Compose**
```bash
docker-compose up -d
```

3. **Executar migrations da base de dados**
```bash
mvn -pl backend flyway:migrate
```

4. **Aceder às aplicações**
- Frontend JSF: http://localhost:8081
- Backend API: http://localhost:8080
- MySQL: localhost:3306 (user: catequese, password: catequese123)
- Redis: localhost:6379

### Desenvolvimento Local

1. **Backend (Spring Boot)**
```bash
cd backend
mvn spring-boot:run -Dspring.profiles.active=dev
```

2. **Frontend (JSF)**
```bash
cd frontend-jsf
mvn clean package
mvn tomcat7:run
```

### Executar Testes

```bash
# Todos os testes
mvn clean test

# Apenas backend
mvn -pl backend test

# Apenas frontend
mvn -pl frontend-jsf test
```

### Profiles Disponíveis

- **dev**: Desenvolvimento local (H2 in-memory, logs debug)
- **staging**: Ambiente de testes (MySQL, logs info)
- **prod**: Produção (MySQL, logs warn, cache Redis ativo)

## Arquitetura

### Backend (Spring Boot)
- **Controller**: Endpoints REST para comunicação com frontend
- **Service**: Lógica de negócio e validações
- **Repository**: Acesso aos dados (JPA/Hibernate)
- **Entity**: Modelos de domínio

### Frontend (JSF)
- **Managed Beans**: Controladores JSF (sem lógica de negócio)
- **Pages**: Páginas XHTML com componentes PrimeFaces
- **Services**: Clientes REST para comunicação com backend
- **Validators**: Validações de formulário

### Separação de Responsabilidades
- Frontend JSF **NÃO** acede diretamente à base de dados
- Toda a lógica de negócio está no backend
- Frontend apenas apresenta dados e captura input do utilizador
- Comunicação via REST API entre camadas

## Comandos Úteis

```bash
# Build completo
mvn clean install

# Executar migrations
mvn -pl backend flyway:migrate

# Package frontend
mvn -pl frontend-jsf package

# Executar checkstyle
mvn checkstyle:check

# Executar SpotBugs
mvn spotbugs:check

# Logs dos containers
docker-compose logs -f

# Parar todos os serviços
docker-compose down
```

## Contribuição

1. Criar branch feature: `git checkout -b feature/nova-funcionalidade`
2. Fazer commit das alterações: `git commit -m 'Adicionar nova funcionalidade'`
3. Push para branch: `git push origin feature/nova-funcionalidade`
4. Criar Pull Request

## Licença

Este projeto está licenciado sob a MIT License - ver ficheiro [LICENSE](LICENSE) para detalhes.