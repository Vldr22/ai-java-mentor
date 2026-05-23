package com.aijavamentor.ai_client;

public interface AiClient {

    String generateQuestion(String topicName);

    String evaluateAnswer(String question, String userAnswer);

}
