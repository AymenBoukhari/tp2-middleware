package com.app.listings.messaging;

import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.application.service.UserService;
import com.app.listings.messaging.exception.BrokerUnavailableException;
import com.app.listings.messaging.exception.InvalidMessageException;
import com.app.listings.messaging.mq.MqMessage;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ListingRepository listingRepository;
    private final UserService userService;
    private final RabbitTemplate rabbitTemplate;

    public MessageServiceImpl(
            MessageRepository messageRepository,
            ListingRepository listingRepository,
            UserService userService,
            RabbitTemplate rabbitTemplate
    ) {
        this.messageRepository = messageRepository;
        this.listingRepository = listingRepository;
        this.userService = userService;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    @Transactional
    public MessageResponse send(
            Long listingId,
            MessageRequest request,
            Authentication authentication
    ) {
        User sender = currentUser(authentication);
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new com.app.listings.domain.exception.ResourceNotFoundException(
                        "Listing not found: " + listingId));

        String body = request.body().trim();
        if (body.isBlank()) {
            throw new InvalidMessageException("Message body must not be blank");
        }

        Long recipientId;
        if (request.inReplyTo() != null) {
            MessageEntity original = messageRepository.findById(request.inReplyTo())
                    .orElseThrow(() -> new InvalidMessageException("Reply target does not exist"));

            if (!listingId.equals(original.getListingId())) {
                throw new InvalidMessageException("Reply target belongs to another listing");
            }

            if (!sender.getId().equals(original.getFromUserId())
                    && !sender.getId().equals(original.getToUserId())) {
                throw new InvalidMessageException("You cannot reply to this message");
            }

            recipientId = sender.getId().equals(original.getFromUserId())
                    ? original.getToUserId()
                    : original.getFromUserId();
        } else {
            recipientId = listing.getOwnerId();
        }

        if (sender.getId().equals(recipientId)) {
            throw new InvalidMessageException("You cannot send a message to yourself");
        }

        UUID messageId = UUID.randomUUID();
        Instant sentAt = Instant.now();

        MessageEntity entity = MessageEntity.create(
                messageId,
                listingId,
                sender.getId(),
                recipientId,
                request.inReplyTo(),
                body,
                sentAt
        );

        messageRepository.saveAndFlush(entity);

        MqMessage event = new MqMessage(
                messageId,
                listingId,
                sender.getId(),
                recipientId,
                request.inReplyTo(),
                body
        );

        try {
            rabbitTemplate.convertAndSend(
                    com.app.listings.messaging.config.RabbitConfig.MAIN_EXCHANGE,
                    com.app.listings.messaging.config.RabbitConfig.MAIN_ROUTING_KEY,
                    event
            );
        } catch (AmqpException ex) {
            throw new BrokerUnavailableException("Messaging broker is unavailable", ex);
        }

        return new MessageResponse(messageId, MessageStatus.SENT);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageView> findThread(Long listingId, Authentication authentication) {
        if (!listingRepository.existsById(listingId)) {
            throw new com.app.listings.domain.exception.ResourceNotFoundException(
                    "Listing not found: " + listingId);
        }

        User user = currentUser(authentication);
        return messageRepository.findThread(listingId, user.getId())
                .stream()
                .map(MessageView::from)
                .toList();
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new InvalidMessageException("Authenticated user is required");
        }
        return userService.findByEmail(authentication.getName());
    }
}