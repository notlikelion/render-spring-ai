# Build stage: compile the application and create an executable Spring Boot JAR.
FROM gradle:8.14.3-jdk21-alpine AS build

WORKDIR /workspace

# Copy build configuration first to maximize dependency-layer caching.
COPY build.gradle settings.gradle gradle.properties ./
RUN gradle dependencies --no-daemon || true

COPY src ./src
RUN gradle bootJar -x test --no-daemon

# Runtime stage: keep the final image small and run as a non-root user.
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/build/libs/*.jar app.jar

USER spring:spring
EXPOSE 8080

# Render provides PORT; application.yml defaults to 8080 for local/container use.
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
