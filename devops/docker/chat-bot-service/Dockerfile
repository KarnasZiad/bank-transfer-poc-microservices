# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY chat-bot-service/pom.xml chat-bot-service/pom.xml

RUN mvn -q -pl chat-bot-service -am -DskipTests dependency:go-offline

COPY chat-bot-service/src chat-bot-service/src

RUN mvn -q -pl chat-bot-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/chat-bot-service/target/*.jar /app/app.jar

EXPOSE 8083
ENTRYPOINT ["java","-jar","/app/app.jar"]
