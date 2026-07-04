FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="mraphaelpy"
LABEL description="Civitas API — Plataforma de Participação Cidadã Digital"
LABEL version="1.0.0"

# Criar usuário não-root por segurança
RUN addgroup -S civitas && adduser -S civitas -G civitas

WORKDIR /app

# Copiar JAR (Assumindo que você usa o mvn package na sua máquina)
COPY target/civitas-api-1.0.0.jar civitas-api.jar

# Criar diretórios necessários e dar permissão
RUN mkdir -p /app/logs /app/uploads/imagens && chown -R civitas:civitas /app

# Trocar para usuário não-root
USER civitas

# Variáveis de ambiente
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport"
ENV SERVER_PORT=8080

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar civitas-api.jar"]
