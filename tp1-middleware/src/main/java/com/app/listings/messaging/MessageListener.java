package com.app.listings.messaging;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.app.listings.messaging.config.RabbitConfig;
import com.app.listings.messaging.mq.MqMessage;

@Component
public class MessageListener {

    private final MessageRepository messageRepository;

    public MessageListener(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @RabbitListener(queues = RabbitConfig.MAIN_QUEUE)
    @Transactional
    public void receive(MqMessage event) {
        MessageEntity message = messageRepository.findById(event.messageId())
                .orElseThrow(() -> new IllegalStateException(
                        "Message not found: " + event.messageId()));

        if (message.getStatus() != MessageStatus.DELIVERED) {
            message.markDelivered();
            messageRepository.save(message);
        }
    }
}