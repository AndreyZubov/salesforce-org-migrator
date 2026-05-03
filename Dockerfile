# syntax=docker/dockerfile:1.7
# Multi-stage build for the migrator CLI.
# 1. builder — compiles the Maven project
# 2. layered — extracts Spring Boot layers for cacheable image rebuilds
# 3. runtime — minimal JRE image

FROM maven:3.9.14-eclipse-temurin-25 AS builder
WORKDIR /workspace
COPY pom.xml ./
COPY migrator-core/pom.xml     migrator-core/
COPY migrator-auth/pom.xml     migrator-auth/
COPY migrator-sfdc/pom.xml     migrator-sfdc/
COPY migrator-staging/pom.xml  migrator-staging/
COPY migrator-engine/pom.xml   migrator-engine/
COPY migrator-cli/pom.xml      migrator-cli/
COPY migrator-app/pom.xml      migrator-app/
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -pl migrator-app -am dependency:go-offline
COPY . .
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests -pl migrator-app -am package

FROM eclipse-temurin:21-jre-alpine AS layered
WORKDIR /layers
COPY --from=builder /workspace/migrator-app/target/*.jar app.jar
RUN java -Djarmode=layertools -jar app.jar extract

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
COPY --from=layered /layers/dependencies/          ./
COPY --from=layered /layers/spring-boot-loader/    ./
COPY --from=layered /layers/snapshot-dependencies/ ./
COPY --from=layered /layers/application/           ./
USER app
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS org.springframework.boot.loader.launch.JarLauncher \"$@\"", "--"]
