# Estágio 1: compila o WAR com o Maven Wrapper do projeto.
# Os testes não rodam aqui porque usam Testcontainers (precisam de Docker); eles rodam no GitHub Actions
# e localmente com ./mvnw verify.
FROM eclipse-temurin:17-jdk AS compilacao
WORKDIR /codigo
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -q dependency:go-offline
COPY src src
RUN --mount=type=cache,target=/root/.m2 sh mvnw -B -q package -DskipTests -Djacoco.skip=true

# Estágio 2: imagem final só com o Java de execução e o WAR executável (Tomcat embutido).
FROM eclipse-temurin:17-jre
RUN groupadd --system loja && useradd --system --gid loja --home-dir /app loja
WORKDIR /app
COPY --from=compilacao --chown=loja:loja /codigo/target/g10-store.war g10-store.war
USER loja
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/g10-store.war"]
