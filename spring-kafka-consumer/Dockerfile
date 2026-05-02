# syntax=docker/dockerfile:1.7
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

ARG MAVEN_CLI_OPTS=""

COPY pom.xml .
RUN mvn -B ${MAVEN_CLI_OPTS} dependency:go-offline

COPY src ./src
RUN mvn -B ${MAVEN_CLI_OPTS} clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]

