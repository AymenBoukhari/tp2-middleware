package com.app.listings.messaging;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;

public record MessageRequest(
        @NotBlank(message = "body must not be blank")
        String body,
        UUID inReplyTo
) {
}