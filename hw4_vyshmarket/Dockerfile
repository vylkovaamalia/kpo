FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/
COPY orders-service/pom.xml orders-service/
COPY payments-service/pom.xml payments-service/
COPY api-gateway/src api-gateway/src
COPY orders-service/src orders-service/src
COPY payments-service/src payments-service/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ARG MODULE
COPY --from=build /workspace/${MODULE}/target/*.jar /app/app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
