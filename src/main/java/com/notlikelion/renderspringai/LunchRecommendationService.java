package com.notlikelion.renderspringai;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class LunchRecommendationService {

    private final RestClient restClient;
    private final GroqProperties properties;

    public LunchRecommendationService(RestClient groqRestClient, GroqProperties properties) {
        this.restClient = groqRestClient;
        this.properties = properties;
    }

    public String recommend(LunchRequest request) {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            throw new IllegalStateException("GROQ_API_KEY 환경변수가 설정되지 않았습니다.");
        }

        String prompt = """
                한국 직장인을 위한 점심 메뉴를 추천해 주세요.
                사용자의 조건을 반영해 메뉴 3가지를 추천하고, 각 메뉴마다 메뉴명,
                추천 이유, 예상 가격대, 곁들이면 좋은 음식을 작성하세요.
                마지막에는 오늘의 최종 추천 하나와 짧은 한마디를 제시하세요.
                한국어로 친근하고 간결하게, 읽기 쉬운 Markdown으로 답변하세요.
                실제 식당이나 가격을 확인한 것처럼 단정하지 말고 가격은 대략적인 범위로 표현하세요.

                [선호 조건]
                기분/상황: %s
                먹고 싶은 종류: %s
                예산: %s
                제외할 음식/재료: %s
                """.formatted(valueOrDefault(request.mood(), "든든하고 맛있는 메뉴"),
                valueOrDefault(request.cuisine(), "아무거나 좋아요"),
                valueOrDefault(request.budget(), "1만 원 안팎"),
                valueOrDefault(request.avoid(), "없음"));

        Map<String, Object> body = Map.of(
                "model", properties.model(),
                "messages", List.of(
                        Map.of("role", "system", "content",
                                "당신은 센스 있는 한국 점심 메뉴 큐레이터입니다. 사용자의 조건을 우선합니다."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.8,
                "max_completion_tokens", 1200
        );

        Map<?, ?> response = restClient.post()
                .uri("/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        String content = extractContent(response);
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("Groq에서 추천 결과를 받지 못했습니다.");
        }
        return content;
    }

    private String extractContent(Map<?, ?> response) {
        if (response == null) {
            return null;
        }

        Object choicesValue = response.get("choices");
        if (!(choicesValue instanceof List<?> choices) || choices.isEmpty()) {
            return null;
        }

        Object firstChoice = choices.get(0);
        if (!(firstChoice instanceof Map<?, ?> choice)) {
            return null;
        }

        Object messageValue = choice.get("message");
        if (!(messageValue instanceof Map<?, ?> message)) {
            return null;
        }

        Object content = message.get("content");
        return content instanceof String text ? text : null;
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }
}
