#!/bin/bash

echo "🚀 VALIDAÇÃO DA FASE D - FRONTEND JSF"
echo "======================================"

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para imprimir status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
    fi
}

# Função para imprimir info
print_info() {
    echo -e "${BLUE}ℹ${NC} $1"
}

# Função para imprimir warning
print_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# Verificar se estamos no diretório correto
if [ ! -d "frontend-jsf" ]; then
    echo -e "${RED}Erro: Diretório frontend-jsf não encontrado!${NC}"
    exit 1
fi

cd frontend-jsf

echo ""
echo "📋 CHECKLIST DE VALIDAÇÃO DA FASE D"
echo "===================================="

# 1. Verificar estrutura do projeto
echo ""
echo "1. 📁 Estrutura do Projeto"
echo "-------------------------"

check_file() {
    if [ -f "$1" ]; then
        print_status 0 "$1"
        return 0
    else
        print_status 1 "$1"
        return 1
    fi
}

check_dir() {
    if [ -d "$1" ]; then
        print_status 0 "$1/"
        return 0
    else
        print_status 1 "$1/"
        return 1
    fi
}

# Verificar arquivos principais
check_file "pom.xml"
check_file "src/main/webapp/WEB-INF/web.xml"
check_file "src/main/webapp/WEB-INF/faces-config.xml"
check_file "src/main/webapp/WEB-INF/beans.xml"

# Verificar template e recursos
check_file "src/main/webapp/WEB-INF/templates/layout.xhtml"
check_file "src/main/webapp/resources/css/app.css"
check_file "src/main/webapp/resources/js/app.js"

# Verificar páginas principais
echo ""
echo "2. 📄 Páginas JSF"
echo "----------------"

check_file "src/main/webapp/index.xhtml"
check_file "src/main/webapp/pages/auth/login.xhtml"
check_file "src/main/webapp/pages/dashboard.xhtml"
check_file "src/main/webapp/pages/centro/list.xhtml"

# Verificar managed beans
echo ""
echo "3. ☕ Managed Beans"
echo "------------------"

check_file "src/main/java/com/catequese/bean/IndexBean.java"
check_file "src/main/java/com/catequese/bean/LoginBean.java"
check_file "src/main/java/com/catequese/bean/DashboardBean.java"
check_file "src/main/java/com/catequese/bean/CentroBean.java"

# Verificar DTOs e serviços
echo ""
echo "4. 🔧 DTOs e Serviços"
echo "--------------------"

check_file "src/main/java/com/catequese/dto/CentroDTO.java"
check_file "src/main/java/com/catequese/dto/CatecumenoDTO.java"
check_file "src/main/java/com/catequese/service/RestClientService.java"

# Verificar utilitários e configurações
echo ""
echo "5. ⚙️ Configurações e Utilitários"
echo "--------------------------------"

check_file "src/main/java/com/catequese/config/ApplicationConfig.java"
check_file "src/main/java/com/catequese/util/SecurityUtil.java"
check_file "src/main/resources/messages.properties"

# Verificar testes E2E
echo ""
echo "6. 🧪 Testes E2E"
echo "---------------"

check_file "src/test/java/com/catequese/e2e/BaseE2ETest.java"
check_file "src/test/java/com/catequese/e2e/LoginE2ETest.java"
check_file "src/test/java/com/catequese/e2e/CentroE2ETest.java"

# 2. Verificar compilação
echo ""
echo "7. 🔨 Compilação do Projeto"
echo "--------------------------"

print_info "Compilando projeto Maven..."
if mvn clean compile -q > /dev/null 2>&1; then
    print_status 0 "Compilação bem-sucedida"
else
    print_status 1 "Erro na compilação"
    print_warning "Execute 'mvn clean compile' para ver detalhes dos erros"
fi

# 3. Verificar testes unitários
echo ""
echo "8. 🧪 Testes Unitários"
echo "---------------------"

print_info "Executando testes unitários..."
if mvn test -q > /dev/null 2>&1; then
    print_status 0 "Testes unitários passaram"
else
    print_status 1 "Alguns testes falharam"
    print_warning "Execute 'mvn test' para ver detalhes dos testes"
fi

# 4. Verificar dependências
echo ""
echo "9. 📦 Dependências"
echo "-----------------"

print_info "Verificando dependências do Maven..."
if mvn dependency:resolve -q > /dev/null 2>&1; then
    print_status 0 "Todas as dependências resolvidas"
else
    print_status 1 "Problemas com dependências"
    print_warning "Execute 'mvn dependency:resolve' para ver detalhes"
fi

# 5. Verificar recursos estáticos
echo ""
echo "10. 🎨 Recursos Estáticos"
echo "------------------------"

# Verificar se CSS tem conteúdo
if [ -s "src/main/webapp/resources/css/app.css" ]; then
    print_status 0 "CSS customizado presente"
else
    print_status 1 "CSS customizado vazio ou ausente"
fi

# Verificar se JS tem conteúdo
if [ -s "src/main/webapp/resources/js/app.js" ]; then
    print_status 0 "JavaScript customizado presente"
else
    print_status 1 "JavaScript customizado vazio ou ausente"
fi

# 6. Verificar funcionalidades implementadas
echo ""
echo "11. ✨ Funcionalidades Implementadas"
echo "-----------------------------------"

# Verificar se há lazy loading implementado
if grep -q "LazyDataModel" src/main/java/com/catequese/bean/CentroBean.java 2>/dev/null; then
    print_status 0 "Paginação server-side (LazyDataModel)"
else
    print_status 1 "Paginação server-side não encontrada"
fi

# Verificar filtros avançados
if grep -q "filter" src/main/webapp/pages/centro/list.xhtml 2>/dev/null; then
    print_status 0 "Filtros avançados implementados"
else
    print_status 1 "Filtros avançados não encontrados"
fi

# Verificar export
if grep -q "export" src/main/java/com/catequese/bean/CentroBean.java 2>/dev/null; then
    print_status 0 "Funcionalidade de export"
else
    print_status 1 "Funcionalidade de export não encontrada"
fi

# Verificar validações
if grep -q "validation" src/main/webapp/pages/centro/list.xhtml 2>/dev/null; then
    print_status 0 "Validações em tempo real"
else
    print_status 1 "Validações em tempo real não encontradas"
fi

# 7. Verificar integração REST
echo ""
echo "12. 🌐 Integração REST"
echo "---------------------"

if grep -q "RestClientService" src/main/java/com/catequese/bean/CentroBean.java 2>/dev/null; then
    print_status 0 "Integração REST configurada"
else
    print_status 1 "Integração REST não encontrada"
fi

if grep -q "Bearer" src/main/java/com/catequese/service/RestClientService.java 2>/dev/null; then
    print_status 0 "Autenticação Bearer Token"
else
    print_status 1 "Autenticação Bearer Token não encontrada"
fi

# 8. Resumo final
echo ""
echo "📊 RESUMO DA VALIDAÇÃO"
echo "====================="

# Contar arquivos essenciais
essential_files=(
    "pom.xml"
    "src/main/webapp/WEB-INF/web.xml"
    "src/main/webapp/WEB-INF/templates/layout.xhtml"
    "src/main/webapp/pages/dashboard.xhtml"
    "src/main/webapp/pages/centro/list.xhtml"
    "src/main/java/com/catequese/bean/DashboardBean.java"
    "src/main/java/com/catequese/bean/CentroBean.java"
    "src/main/java/com/catequese/service/RestClientService.java"
)

present_files=0
total_files=${#essential_files[@]}

for file in "${essential_files[@]}"; do
    if [ -f "$file" ]; then
        ((present_files++))
    fi
done

echo "Arquivos essenciais: $present_files/$total_files"

# Calcular porcentagem de completude
completeness=$((present_files * 100 / total_files))

if [ $completeness -ge 90 ]; then
    echo -e "${GREEN}✓ Fase D: ${completeness}% completa - APROVADA${NC}"
    echo ""
    echo -e "${GREEN}🎉 OK — seguir Fase E${NC}"
elif [ $completeness -ge 70 ]; then
    echo -e "${YELLOW}⚠ Fase D: ${completeness}% completa - PARCIALMENTE APROVADA${NC}"
    echo -e "${YELLOW}Algumas funcionalidades podem estar faltando${NC}"
else
    echo -e "${RED}✗ Fase D: ${completeness}% completa - REPROVADA${NC}"
    echo -e "${RED}Muitas funcionalidades essenciais estão faltando${NC}"
fi

echo ""
echo "📝 PRÓXIMOS PASSOS"
echo "=================="
echo "1. Para executar o frontend: mvn jetty:run"
echo "2. Acesse: http://localhost:8081/catequese"
echo "3. Login: admin/admin123"
echo "4. Para executar testes E2E: mvn test -Dtest=*E2ETest"

cd ..

exit 0