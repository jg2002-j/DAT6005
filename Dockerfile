# syntax=docker/dockerfile:1.7
FROM docker.io/library/maven:3.9.16-eclipse-temurin-21-alpine AS build

WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B dependency:go-offline

COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B clean verify

FROM docker.io/library/eclipse-temurin:21-jre-alpine AS runtime

ARG APP_VERSION=development
LABEL org.opencontainers.image.title="DAT6005 Study Planner" \
      org.opencontainers.image.version="${APP_VERSION}" \
      org.opencontainers.image.description="DevOps lifecycle case-study application"

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /deployments
COPY --from=build /workspace/target/quarkus-app/lib/ ./lib/
COPY --from=build /workspace/target/quarkus-app/*.jar ./
COPY --from=build /workspace/target/quarkus-app/app/ ./app/
COPY --from=build /workspace/target/quarkus-app/quarkus/ ./quarkus/

USER appuser
EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=5 \
  CMD wget --quiet --spider http://localhost:8080/q/health/ready || exit 1

ENTRYPOINT ["java", "-jar", "/deployments/quarkus-run.jar"]
