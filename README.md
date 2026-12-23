# render-spring-ai

A minimal Spring Boot 4 MVC application using Thymeleaf, packaged for deployment on [Render](https://render.com/).

## Stack

- Java 21
- Spring Boot 4.0.1
- Spring MVC + Thymeleaf
- Gradle (Groovy DSL)
- Multi-stage Docker build

## Run locally

Requires JDK 21 and Gradle 8.14.3 or later.

```bash
gradle bootRun
```

Open http://localhost:8080.

## Build and run with Docker

```bash
docker build -t render-spring-ai .
docker run --rm -p 8080:8080 render-spring-ai
```

The application listens on Render's `PORT` environment variable and defaults to `8080` when it is not set.

## Deploy on Render

1. Create a **Web Service** and connect this repository.
2. Select **Docker** as the runtime/environment.
3. Leave the Dockerfile path as `./Dockerfile`.
4. Deploy. Render builds the image directly from the Dockerfile; no GitHub Actions workflow is required.

The Dockerfile builds the executable JAR in a Gradle/JDK 21 stage and copies it into a lightweight JRE 21 runtime image. The runtime process runs as a non-root user.
