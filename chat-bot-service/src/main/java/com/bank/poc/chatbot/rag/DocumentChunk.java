package com.bank.poc.chatbot.rag;

public record DocumentChunk(
        String source,
        int chunkIndex,
        String text
) {
}
