# syntax=docker/dockerfile:1
# Dockerfile UNIQUE pour les 8 micro-services (build multi-étapes).
# Le module à construire est passé en argument SERVICE (voir docker-compose.yml).

# --- Étape 1 : compilation avec Maven + JDK 21 ---
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /build
COPY . .
# Cache Maven partagé entre les builds : dépendances téléchargées une seule fois
RUN --mount=type=cache,target=/root/.m2 \
    mvn -q -B -pl ${SERVICE} -am package -DskipTests

# --- Étape 2 : image d'exécution légère (JRE seulement) ---
FROM eclipse-temurin:21-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /build/${SERVICE}/target/${SERVICE}-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]