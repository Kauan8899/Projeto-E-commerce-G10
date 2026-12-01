FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
COPY sql/03-pedidos.sql sql/03-pedidos.sql
RUN mvn --batch-mode clean verify

FROM tomcat:9.0-jdk17-temurin
COPY --from=build /app/target/g10.war /usr/local/tomcat/webapps/g10.war
