package com.app.listings.messaging;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "message")
public class MessageEntity {

    @Id
    @Column(name = "message_id", nullable = false, updatable = false)
    private UUID messageId;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "from_user_id", nullable = false)
    private Long fromUserId;

    @Column(name = "to_user_id", nullable = false)
    private Long toUserId;

    @Column(name = "in_reply_to_message_id")
    private UUID inReplyToMessageId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MessageStatus status;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    protected MessageEntity() {
    }

    public static MessageEntity create(
            UUID messageId,
            Long listingId,
            Long fromUserId,
            Long toUserId,
            UUID inReplyToMessageId,
            String body,
            Instant sentAt
    ) {
        MessageEntity message = new MessageEntity();
        message.messageId = messageId;
        message.listingId = listingId;
        message.fromUserId = fromUserId;
        message.toUserId = toUserId;
        message.inReplyToMessageId = inReplyToMessageId;
        message.body = body;
        message.status = MessageStatus.SENT;
        message.sentAt = sentAt;
        return message;
    }

    public UUID getMessageId() { return messageId; }
    public Long getListingId() { return listingId; }
    public Long getFromUserId() { return fromUserId; }
    public Long getToUserId() { return toUserId; }
    public UUID getInReplyToMessageId() { return inReplyToMessageId; }
    public String getBody() { return body; }
    public MessageStatus getStatus() { return status; }
    public Instant getSentAt() { return sentAt; }
    public Instant getDeliveredAt() { return deliveredAt; }

    public void markDelivered() {
        this.status = MessageStatus.DELIVERED;
        this.deliveredAt = Instant.now();
    }
}