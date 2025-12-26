# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml ./
COPY beneficiary-service/pom.xml beneficiary-service/pom.xml

RUN mvn -q -pl beneficiary-service -am -DskipTests dependency:go-offline

COPY beneficiary-service/src beneficiary-service/src

RUN mvn -q -pl beneficiary-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /workspace/beneficiary-service/target/*.jar /app/app.jar

EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
