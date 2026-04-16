# ==============================================================
# Stage 1 — Build
# ==============================================================
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /app

# Copiar arquivos de dependências primeiro (cache layer)
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

# Tornar o mvnw executável e baixar dependências
RUN chmod +x ./mvnw && \
    ./mvnw dependency:go-offline -B --no-transfer-progress

# Copiar código-fonte e compilar
COPY src ./src
RUN ./mvnw package -DskipTests -B --no-transfer-progress

# ==============================================================
# Stage 2 — Runtime (imagem mínima)
# ==============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

LABEL maintainer="mraphaelpy"
LABEL description="Civitas API — Plataforma de Participação Cidadã Digital"
LABEL version="1.0.0"

# Criar usuário não-root por segurança
RUN addgroup -S civitas && adduser -S civitas -G civitas

WORKDIR /app

# Copiar JAR do estágio anterior
COPY --from=builder /app/target/*.jar civitas-api.jar

# Criar diretório de logs
RUN mkdir -p /app/logs && chown -R civitas:civitas /app

# Trocar para usuário não-root
USER civitas

# Variáveis de ambiente padrão
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport"
ENV SERVER_PORT=8080

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar civitas-api.jar"]
