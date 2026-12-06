# Build em dois estagios: compila com Maven e executa apenas com o JRE.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Dependencias em camada separada para aproveitar cache
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:21-jre

# curl serve ao healthcheck; usuario sem privilegio roda a aplicacao
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/* \
 && useradd --system --uid 1001 --create-home app

WORKDIR /app
COPY --from=build /app/target/giro-certo-0.1.0.jar app.jar

# Pasta do SQLite precisa existir e pertencer ao usuario da aplicacao
RUN mkdir -p /app/dados && chown -R app:app /app
USER app

ENV SPRING_PROFILES_ACTIVE=prod \
    PORT=8080 \
    GIROCERTO_DB=/app/dados/girocerto.db \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

VOLUME ["/app/dados"]
EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD curl -fsS "http://127.0.0.1:${PORT}/login" || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
