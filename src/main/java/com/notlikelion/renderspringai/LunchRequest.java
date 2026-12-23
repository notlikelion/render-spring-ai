package com.notlikelion.renderspringai;

public record LunchRequest(
        String mood,
        String cuisine,
        String budget,
        String avoid
) {
}
