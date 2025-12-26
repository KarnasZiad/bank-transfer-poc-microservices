# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY discovery-service/pom.xml discovery-service/pom.xml

RUN mvn -q -pl discovery-service -am -DskipTests dependency:go-offline

COPY discovery-service/src discovery-service/src

RUN mvn -q -pl discovery-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/discovery-service/target/*.jar /app/app.jar

EXPOSE 8761
ENTRYPOINT ["java","-jar","/app/app.jar"]
