package com.bank.poc.chatbot.web.dto;

import java.util.List;

public record AskResponse(
        String answer,
        List<SourceChunk> sources
) {
    public record SourceChunk(String source, int chunkIndex, String excerpt) {
    }
}
