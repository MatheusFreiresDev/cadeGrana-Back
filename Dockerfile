FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# Os testes precisam de Docker (Testcontainers): rode `mvn test` antes de gerar a imagem
RUN --mount=type=cache,target=/root/.m2 mvn -q -B package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER 1000
EXPOSE 8080
# created_at usa o fuso da JVM
# Opções para caber em 512 MB e iniciar mais rápido com pouca CPU
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-XX:MaxRAMPercentage=40", "-Xss512k", "-Duser.timezone=America/Sao_Paulo", "-jar", "app.jar"]
