package com.app.listings.messaging.mq;

import java.util.UUID;

public record MqMessage(
        UUID messageId,
        Long listingId,
        Long fromUserId,
        Long toUserId,
        UUID inReplyToMessageId,
        String body
) {
}