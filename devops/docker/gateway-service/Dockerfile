# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY gateway-service/pom.xml gateway-service/pom.xml

RUN mvn -q -pl gateway-service -am -DskipTests dependency:go-offline

COPY gateway-service/src gateway-service/src

RUN mvn -q -pl gateway-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/gateway-service/target/*.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
