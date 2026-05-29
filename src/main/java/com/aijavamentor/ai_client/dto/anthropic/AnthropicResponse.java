package com.aijavamentor.ai_client.dto.anthropic;

import java.util.List;

public record AnthropicResponse(
        List<AnthropicContent> content
) {
}
