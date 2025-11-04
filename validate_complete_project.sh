#!/bin/bash

echo "🔍 VALIDAÇÃO COMPLETA DO PROJETO - BACKEND E FRONTEND"
echo "===================================================="

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Função para imprimir status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✅ $2${NC}"
    else
        echo -e "${RED}❌ $2${NC}"
    fi
}

# Função para imprimir seção
print_section() {
    echo -e "\n${BLUE}📋 $1${NC}"
    echo "----------------------------------------"
}

# 1. VALIDAÇÃO DO BACKEND
print_section "VALIDAÇÃO DO BACKEND"

echo "🔧 Compilando backend..."
cd backend
mvn clean compile -q
BACKEND_COMPILE_STATUS=$?
print_status $BACKEND_COMPILE_STATUS "Compilação do Backend"

if [ $BACKEND_COMPILE_STATUS -eq 0 ]; then
    echo "🧪 Executando testes do backend..."
    mvn test -q
    BACKEND_TEST_STATUS=$?
    print_status $BACKEND_TEST_STATUS "Testes do Backend"
else
    echo -e "${YELLOW}⚠️  Pulando testes devido a erro de compilação${NC}"
    BACKEND_TEST_STATUS=1
fi

cd ..

# 2. VALIDAÇÃO DO FRONTEND
print_section "VALIDAÇÃO DO FRONTEND"

echo "🔧 Compilando frontend..."
cd frontend-jsf
mvn clean compile -q
FRONTEND_COMPILE_STATUS=$?
print_status $FRONTEND_COMPILE_STATUS "Compilação do Frontend"

if [ $FRONTEND_COMPILE_STATUS -eq 0 ]; then
    echo "🧪 Executando testes do frontend..."
    mvn test -q
    FRONTEND_TEST_STATUS=$?
    print_status $FRONTEND_TEST_STATUS "Testes do Frontend"
else
    echo -e "${YELLOW}⚠️  Pulando testes devido a erro de compilação${NC}"
    FRONTEND_TEST_STATUS=1
fi

cd ..

# 3. VERIFICAÇÃO DE ESTRUTURA
print_section "VERIFICAÇÃO DE ESTRUTURA"

echo "📁 Verificando estrutura de diretórios..."

# Verificar estrutura do backend
if [ -d "backend/src/main/java/com/catequese" ]; then
    echo -e "${GREEN}✅ Estrutura do backend OK${NC}"
    BACKEND_STRUCTURE=0
else
    echo -e "${RED}❌ Estrutura do backend com problemas${NC}"
    BACKEND_STRUCTURE=1
fi

# Verificar estrutura do frontend
if [ -d "frontend-jsf/src/main/java/com/catequese" ]; then
    echo -e "${GREEN}✅ Estrutura do frontend OK${NC}"
    FRONTEND_STRUCTURE=0
else
    echo -e "${RED}❌ Estrutura do frontend com problemas${NC}"
    FRONTEND_STRUCTURE=1
fi

# 4. VERIFICAÇÃO DE DEPENDÊNCIAS
print_section "VERIFICAÇÃO DE DEPENDÊNCIAS"

echo "📦 Verificando dependências do backend..."
cd backend
mvn dependency:resolve -q
BACKEND_DEPS=$?
print_status $BACKEND_DEPS "Dependências do Backend"
cd ..

echo "📦 Verificando dependências do frontend..."
cd frontend-jsf
mvn dependency:resolve -q
FRONTEND_DEPS=$?
print_status $FRONTEND_DEPS "Dependências do Frontend"
cd ..

# 5. RESUMO FINAL
print_section "RESUMO FINAL"

TOTAL_ERRORS=0

if [ $BACKEND_COMPILE_STATUS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $BACKEND_TEST_STATUS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $FRONTEND_COMPILE_STATUS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $FRONTEND_TEST_STATUS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $BACKEND_STRUCTURE -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $FRONTEND_STRUCTURE -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $BACKEND_DEPS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

if [ $FRONTEND_DEPS -ne 0 ]; then
    ((TOTAL_ERRORS++))
fi

echo "📊 Resultados:"
echo "   - Backend Compilação: $([ $BACKEND_COMPILE_STATUS -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"
echo "   - Backend Testes: $([ $BACKEND_TEST_STATUS -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"
echo "   - Frontend Compilação: $([ $FRONTEND_COMPILE_STATUS -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"
echo "   - Frontend Testes: $([ $FRONTEND_TEST_STATUS -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"
echo "   - Estruturas: $([ $BACKEND_STRUCTURE -eq 0 ] && [ $FRONTEND_STRUCTURE -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"
echo "   - Dependências: $([ $BACKEND_DEPS -eq 0 ] && [ $FRONTEND_DEPS -eq 0 ] && echo "✅ OK" || echo "❌ ERRO")"

if [ $TOTAL_ERRORS -eq 0 ]; then
    echo -e "\n${GREEN}🎉 PROJETO VALIDADO COM SUCESSO!${NC}"
    echo -e "${GREEN}Todos os componentes estão funcionando corretamente.${NC}"
    exit 0
else
    echo -e "\n${RED}⚠️  PROJETO COM $TOTAL_ERRORS ERRO(S)${NC}"
    echo -e "${RED}Verifique os logs acima para mais detalhes.${NC}"
    exit 1
fi