package com.app.listings.messaging;

import java.util.UUID;

public record MessageResponse(
        UUID messageId,
        MessageStatus status
) {
}