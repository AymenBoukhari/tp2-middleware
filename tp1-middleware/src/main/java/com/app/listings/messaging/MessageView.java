package com.app.listings.messaging;

import java.time.Instant;
import java.util.UUID;

public record MessageView(
        UUID messageId,
        Long listingId,
        Long fromUserId,
        Long toUserId,
        UUID inReplyToMessageId,
        String body,
        MessageStatus status,
        Instant sentAt,
        Instant deliveredAt
) {
    public static MessageView from(MessageEntity message) {
        return new MessageView(
                message.getMessageId(),
                message.getListingId(),
                message.getFromUserId(),
                message.getToUserId(),
                message.getInReplyToMessageId(),
                message.getBody(),
                message.getStatus(),
                message.getSentAt(),
                message.getDeliveredAt()
        );
    }
}