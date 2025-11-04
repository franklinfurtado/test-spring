# Multi-stage build para Frontend JSF
FROM openjdk:8-jdk-alpine AS build

# Instalar Maven
RUN apk add --no-cache maven

# Definir diretório de trabalho
WORKDIR /app

# Copiar arquivos de configuração Maven
COPY pom.xml .
COPY src ./src

# Build da aplicação
RUN mvn clean package -DskipTests

# Imagem final com Tomcat
FROM tomcat:8.5-jre8-alpine

# Remover aplicações padrão do Tomcat
RUN rm -rf /usr/local/tomcat/webapps/*

# Copiar WAR da aplicação
COPY --from=build /app/target/gestao-catequese-frontend.war /usr/local/tomcat/webapps/ROOT.war

# Criar diretório de logs
RUN mkdir -p /app/logs && chown -R tomcat:tomcat /app

# Configurar variáveis de ambiente
ENV CATALINA_OPTS="-Dbackend.api.url=http://backend:8080/api"

# Expor porta
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/ || exit 1

# Comando de inicialização
CMD ["catalina.sh", "run"]