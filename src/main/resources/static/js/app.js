const form = document.querySelector("#lunch-form");
const submitButton = document.querySelector("#recommend-button");
const result = document.querySelector("#recommendation");
const status = document.querySelector("#status");

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    submitButton.disabled = true;
    submitButton.textContent = "메뉴 고르는 중...";
    result.hidden = true;
    status.textContent = "GPT-OSS 120B가 오늘의 점심을 고민하고 있어요.";

    const formData = new FormData(form);
    const payload = Object.fromEntries(formData.entries());

    try {
        const response = await fetch("/api/recommendations", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        });
        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.error || "추천 요청에 실패했습니다.");
        }

        result.textContent = data.recommendation;
        result.hidden = false;
        status.textContent = "오늘의 점심 추천이 도착했어요!";
    } catch (error) {
        status.textContent = error.message || "잠시 후 다시 시도해 주세요.";
    } finally {
        submitButton.disabled = false;
        submitButton.textContent = "점심 메뉴 추천받기";
    }
});
