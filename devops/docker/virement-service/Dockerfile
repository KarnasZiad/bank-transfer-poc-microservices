# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY virement-service/pom.xml virement-service/pom.xml

RUN mvn -q -pl virement-service -am -DskipTests dependency:go-offline

COPY virement-service/src virement-service/src

RUN mvn -q -pl virement-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/virement-service/target/*.jar /app/app.jar

EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
