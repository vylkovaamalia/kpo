FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/
COPY file-storing-service/pom.xml file-storing-service/
COPY file-analysis-service/pom.xml file-analysis-service/
ARG MODULE
COPY ${MODULE}/src ./${MODULE}/src
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -ntp -pl "${MODULE}" -am package -DskipTests && \
    cp "${MODULE}"/target/*.jar /app.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
