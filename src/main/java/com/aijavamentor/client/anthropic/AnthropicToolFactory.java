package com.aijavamentor.client.anthropic;

import com.aijavamentor.client.tool.FeedbackTool;
import com.aijavamentor.client.tool.JsonSchema;
import com.aijavamentor.client.tool.QuestionsTool;
import com.aijavamentor.domain.enums.CodeLanguage;
import com.aijavamentor.domain.enums.ExplanationType;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.Tool;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Сборка JSON-схем инструментов Anthropic для структурного вывода.
 * Определения строятся один раз при старте и переиспользуются.
 */
public class AnthropicToolFactory {

    private final Tool questionsTool;
    private final Tool feedbackTool;

    public AnthropicToolFactory() {
        this.questionsTool = buildQuestionsTool();
        this.feedbackTool = buildFeedbackTool();
    }

    public Tool questionsTool() {
        return questionsTool;
    }

    public Tool feedbackTool() {
        return feedbackTool;
    }

    private Tool buildQuestionsTool() {
        Tool.InputSchema.Properties properties = Tool.InputSchema.Properties.builder()
                .putAdditionalProperty(QuestionsTool.FIELD_QUESTIONS, JsonValue.from(Map.of(
                        JsonSchema.TYPE, JsonSchema.ARRAY,
                        JsonSchema.DESCRIPTION, QuestionsTool.QUESTIONS_DESCRIPTION,
                        JsonSchema.ITEMS, Map.of(JsonSchema.TYPE, JsonSchema.STRING)
                )))
                .build();
        Tool.InputSchema schema = Tool.InputSchema.builder()
                .properties(properties)
                .required(List.of(QuestionsTool.FIELD_QUESTIONS))
                .build();
        return Tool.builder()
                .name(QuestionsTool.NAME)
                .description(QuestionsTool.DESCRIPTION)
                .inputSchema(schema)
                .build();
    }

    private Tool buildFeedbackTool() {
        Map<String, Object> blockSchema = Map.of(
                JsonSchema.TYPE, JsonSchema.OBJECT,
                JsonSchema.PROPERTIES, Map.of(
                        FeedbackTool.FIELD_TYPE, Map.of(
                                JsonSchema.TYPE, JsonSchema.STRING, JsonSchema.ENUM, typeValues()),
                        FeedbackTool.FIELD_CONTENT, Map.of(
                                JsonSchema.TYPE, JsonSchema.STRING),
                        FeedbackTool.FIELD_LANGUAGE, Map.of(
                                JsonSchema.TYPE, JsonSchema.STRING, JsonSchema.ENUM, languageValues())
                ),
                JsonSchema.REQUIRED, List.of(FeedbackTool.FIELD_TYPE, FeedbackTool.FIELD_CONTENT)
        );

        Tool.InputSchema.Properties properties = Tool.InputSchema.Properties.builder()
                .putAdditionalProperty(FeedbackTool.FIELD_SCORE, JsonValue.from(Map.of(
                        JsonSchema.TYPE, JsonSchema.INTEGER,
                        JsonSchema.DESCRIPTION, FeedbackTool.SCORE_DESCRIPTION)))
                .putAdditionalProperty(FeedbackTool.FIELD_FEEDBACK, JsonValue.from(Map.of(
                        JsonSchema.TYPE, JsonSchema.STRING,
                        JsonSchema.DESCRIPTION, FeedbackTool.FEEDBACK_DESCRIPTION)))
                .putAdditionalProperty(FeedbackTool.FIELD_EXPLANATION, JsonValue.from(Map.of(
                        JsonSchema.TYPE, JsonSchema.ARRAY,
                        JsonSchema.DESCRIPTION, FeedbackTool.EXPLANATION_DESCRIPTION,
                        JsonSchema.ITEMS, blockSchema)))
                .build();
        Tool.InputSchema schema = Tool.InputSchema.builder()
                .properties(properties)
                .required(List.of(
                        FeedbackTool.FIELD_SCORE, FeedbackTool.FIELD_FEEDBACK, FeedbackTool.FIELD_EXPLANATION))
                .build();
        return Tool.builder()
                .name(FeedbackTool.NAME)
                .description(FeedbackTool.DESCRIPTION)
                .inputSchema(schema)
                .eagerInputStreaming(true)
                .build();
    }

    private List<String> typeValues() {
        return Arrays.stream(ExplanationType.values()).map(ExplanationType::getValue).toList();
    }

    private List<String> languageValues() {
        return Arrays.stream(CodeLanguage.values()).map(CodeLanguage::getValue).toList();
    }
}
