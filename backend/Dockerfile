# syntax=docker/dockerfile:1.7
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# Cache Maven artifacts and retry transient Central rate limits in clean CI builders.
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    for attempt in 1 2 3 4 5; do \
      mvn -B -ntp -U -Dmaven.wagon.http.retryHandler.count=5 -DskipTests package && exit 0; \
      status=$?; \
      if [ "$attempt" -eq 5 ]; then exit "$status"; fi; \
      echo "Maven dependency resolution failed (attempt $attempt); retrying after backoff"; \
      sleep $((attempt * 10)); \
    done; exit 1

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /workspace/target/agent-registry-0.1.0-SNAPSHOT.jar /app/app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
