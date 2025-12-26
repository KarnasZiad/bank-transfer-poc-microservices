# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY config-service/pom.xml config-service/pom.xml

# Pre-fetch deps for better caching
RUN mvn -q -pl config-service -am -DskipTests dependency:go-offline

COPY config-service/src config-service/src

RUN mvn -q -pl config-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/config-service/target/*.jar /app/app.jar

EXPOSE 8888
ENTRYPOINT ["java","-jar","/app/app.jar"]
