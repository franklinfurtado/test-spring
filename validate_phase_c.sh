#!/bin/bash

# Script de Validação da Fase C - Backend Spring Boot
# Sistema de Gestão de Catequese

echo "🔍 VALIDAÇÃO DA FASE C - BACKEND SPRING BOOT"
echo "============================================="

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Contadores
PASSED=0
FAILED=0

# Função para verificar se arquivo existe
check_file() {
    if [ -f "$1" ]; then
        echo -e "${GREEN}✅ $1${NC}"
        ((PASSED++))
    else
        echo -e "${RED}❌ $1 - MISSING${NC}"
        ((FAILED++))
    fi
}

echo -e "\n${BLUE}🏛️ VERIFICANDO ESTRUTURA DO BACKEND${NC}"
echo "-----------------------------------"

# Verificar aplicação principal
echo "📱 Aplicação Principal:"
check_file "backend/src/main/java/com/catequese/GestaoCategueseApplication.java"

# Verificar configurações
echo -e "\n⚙️ Configurações:"
check_file "backend/src/main/java/com/catequese/config/RedisConfig.java"
check_file "backend/src/main/java/com/catequese/config/SwaggerConfig.java"
check_file "backend/src/main/resources/application.yml"

# Verificar entidades
echo -e "\n🗃️ Entidades:"
check_file "backend/src/main/java/com/catequese/entity/BaseEntity.java"
check_file "backend/src/main/java/com/catequese/entity/Centro.java"
check_file "backend/src/main/java/com/catequese/entity/Catecumeno.java"
check_file "backend/src/main/java/com/catequese/entity/Matricula.java"
check_file "backend/src/main/java/com/catequese/entity/Etapa.java"
check_file "backend/src/main/java/com/catequese/entity/Horario.java"
check_file "backend/src/main/java/com/catequese/entity/Turma.java"

# Verificar DTOs
echo -e "\n📋 DTOs:"
check_file "backend/src/main/java/com/catequese/dto/CentroDTO.java"
check_file "backend/src/main/java/com/catequese/dto/CatecumenoDTO.java"
check_file "backend/src/main/java/com/catequese/dto/MatriculaDTO.java"
check_file "backend/src/main/java/com/catequese/dto/EtapaDTO.java"
check_file "backend/src/main/java/com/catequese/dto/HorarioDTO.java"

# Verificar Controllers
echo -e "\n🎮 Controllers:"
check_file "backend/src/main/java/com/catequese/controller/CentroController.java"
check_file "backend/src/main/java/com/catequese/controller/CatecumenoController.java"
check_file "backend/src/main/java/com/catequese/controller/MatriculaController.java"
check_file "backend/src/main/java/com/catequese/controller/EtapaController.java"
check_file "backend/src/main/java/com/catequese/controller/HorarioController.java"

# Verificar Services
echo -e "\n🔧 Services:"
check_file "backend/src/main/java/com/catequese/service/CentroService.java"
check_file "backend/src/main/java/com/catequese/service/CatecumenoService.java"
check_file "backend/src/main/java/com/catequese/service/MatriculaService.java"
check_file "backend/src/main/java/com/catequese/service/EtapaService.java"
check_file "backend/src/main/java/com/catequese/service/HorarioService.java"

# Verificar Repositories
echo -e "\n🗄️ Repositories:"
check_file "backend/src/main/java/com/catequese/repository/CentroRepository.java"
check_file "backend/src/main/java/com/catequese/repository/CatecumenoRepository.java"
check_file "backend/src/main/java/com/catequese/repository/MatriculaRepository.java"
check_file "backend/src/main/java/com/catequese/repository/EtapaRepository.java"
check_file "backend/src/main/java/com/catequese/repository/HorarioRepository.java"

# Verificar Mappers
echo -e "\n🗺️ Mappers:"
check_file "backend/src/main/java/com/catequese/mapper/CentroMapper.java"
check_file "backend/src/main/java/com/catequese/mapper/CatecumenoMapper.java"
check_file "backend/src/main/java/com/catequese/mapper/MatriculaMapper.java"
check_file "backend/src/main/java/com/catequese/mapper/EtapaMapper.java"
check_file "backend/src/main/java/com/catequese/mapper/HorarioMapper.java"

echo -e "\n${BLUE}📊 RESUMO DA VALIDAÇÃO${NC}"
echo "====================="
echo -e "${GREEN}✅ Arquivos encontrados: $PASSED${NC}"
echo -e "${RED}❌ Arquivos faltando: $FAILED${NC}"

if [ $FAILED -eq 0 ]; then
    echo -e "\n${GREEN}🎉 ESTRUTURA DA FASE C VALIDADA COM SUCESSO!${NC}"
    exit 0
else
    echo -e "\n${RED}⚠️ VALIDAÇÃO FALHOU - $FAILED arquivos em falta${NC}"
    exit 1
fi