# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar ----------
FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /workspace

# Primero solo lo que define las dependencias: Docker reutiliza esta capa
# mientras el pom.xml no cambie, y las compilaciones siguientes son mucho más rápidas.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q -DskipTests package

# ---------- Etapa 2: ejecutar ----------
FROM eclipse-temurin:21-jre-noble
WORKDIR /app

# La aplicación no corre como root: si alguien la vulnera, tiene menos poder dentro del contenedor.
RUN groupadd --system nous \
    && useradd --system --gid nous --no-create-home --shell /usr/sbin/nologin nous

COPY --from=build --chown=nous:nous /workspace/target/*.jar app.jar

USER nous
EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
