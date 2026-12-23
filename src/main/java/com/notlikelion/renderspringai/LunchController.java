package com.notlikelion.renderspringai;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Controller
public class LunchController {

    private final LunchRecommendationService recommendationService;

    public LunchController(LunchRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/api/recommendations")
    @ResponseBody
    public Map<String, String> recommend(@RequestBody LunchRequest request) {
        return Map.of("recommendation", recommendationService.recommend(request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception exception) {
        String message = exception instanceof IllegalStateException
                ? exception.getMessage()
                : "메뉴 추천 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.";
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("error", message));
    }
}
