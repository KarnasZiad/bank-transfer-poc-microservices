package com.bank.poc.chatbot.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AskRequest(
        @NotBlank String question
) {
}
