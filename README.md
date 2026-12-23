# 오늘 뭐 먹지? — AI 점심 메뉴 추천

Groq의 GPT-OSS 120B가 사용자의 기분, 음식 취향, 예산을 반영해 점심 메뉴 3가지를 추천하는 Spring MVC 웹 애플리케이션입니다.

## Stack

- Java 21
- Spring Boot 4.0.1
- Spring MVC + Thymeleaf
- Gradle (Groovy DSL)
- Groq Chat Completions API (OpenAI-compatible HTTP)
- Vanilla JavaScript + CSS
- Multi-stage Docker build / Render

## Groq API integration

Spring AI나 OpenAI SDK를 사용하지 않습니다. Spring의 `RestClient`로 아래 API를 직접 호출합니다.

- Endpoint: `https://api.groq.com/openai/v1/chat/completions`
- Model: `openai/gpt-oss-120b`
- Authentication: `Authorization: Bearer ${GROQ_API_KEY}`

Groq API key is read from the `GROQ_API_KEY` environment variable. It is never exposed to browser JavaScript.

## Run locally

Requires JDK 21 and Gradle 8.14.3 or later.

```bash
export GROQ_API_KEY="your-groq-api-key"
gradle bootRun
```

Open http://localhost:8080.

## Render deployment

1. Create a **Web Service** and connect this repository.
2. Select **Docker** as the runtime/environment.
3. Keep the Dockerfile path as `./Dockerfile`.
4. In the Render service's **Environment** settings, add:
   - Key: `GROQ_API_KEY`
   - Value: your Groq API key
5. Deploy or trigger a new deploy after adding the variable.

The application listens on Render's `PORT` environment variable and defaults to `8080`.

## API

`POST /api/recommendations`

Request:

```json
{
  "mood": "든든하고 배부르게",
  "cuisine": "한식",
  "budget": "1만 원에서 1만 5천 원",
  "avoid": "고수, 해산물"
}
```

Response:

```json
{
  "recommendation": "..."
}
```

The browser calls this endpoint with `fetch`. The Groq key remains server-side.

## Build and run with Docker

```bash
docker build -t render-spring-ai .
docker run --rm -e GROQ_API_KEY="your-groq-api-key" -p 8080:8080 render-spring-ai
```

The Dockerfile builds the executable JAR in a Gradle/JDK 21 stage and copies it into a lightweight JRE 21 runtime image. The runtime process runs as a non-root user.
