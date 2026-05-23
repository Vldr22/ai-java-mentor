package com.aijavamentor.ai_client;

import org.springframework.stereotype.Component;

@Component
public class MockAiClient implements  AiClient {

    @Override
    public String generateQuestion(String topicName) {
        return "Что такое " + topicName + "? (mock вопрос)";
    }

    @Override
    public String evaluateAnswer(String question, String userAnswer) {
        return """
                {
                  "score": 7,
                  "feedback": "Хороший ответ, но можно добавить больше деталей.",
                  "missedPoints": ["thread safety", "happens-before"]
                }
                """;
    }
}
