
# syntax=docker/dockerfile:1.7

# Estágio 1: compilação
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copia os arquivos que definem as dependências
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

RUN chmod +x mvnw

# Baixa as dependências e mantém o cache
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B dependency:go-offline

# Copia o código somente depois das dependências aa
COPY src ./src

# Compila a aplicação reaproveitando o cache Maven
RUN --mount=type=cache,target=/root/.m2 \
    MAVEN_OPTS="-Xms64m -Xmx256m -XX:MaxMetaspaceSize=128m" \
    ./mvnw -B clean package -DskipTests

# Estágio 2: execução
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/avisaai-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
