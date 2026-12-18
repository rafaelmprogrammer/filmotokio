# ---------- Fase 1: compilar ----------
FROM maven:3.9-eclipse-temurin-11 AS build
WORKDIR /build
# Primeiro só o pom.xml, para o Docker guardar as dependências em cache
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Fase 2: correr ----------
FROM eclipse-temurin:11-jre
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
# Cartazes carregados e CSV do processo batch ficam em volumes (ver docker-compose.yml)
RUN mkdir -p uploads/posters batch-output
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
