package com.autoarchai.reasoning.prompt;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record PromptVersion(
        String id,
        String version,
        String description,
        LocalDateTime created
) {}
