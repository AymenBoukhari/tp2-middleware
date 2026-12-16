package com.app.listings.messaging.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String MAIN_EXCHANGE = "listings.direct";
    public static final String MAIN_QUEUE = "listings.messages";
    public static final String MAIN_ROUTING_KEY = "listings.messages";

    public static final String DLX_EXCHANGE = "listings.messages.dlx";
    public static final String DLQ_QUEUE = "listings.messages.dlq";
    public static final String DLQ_ROUTING_KEY = "listings.messages.dlq";

    @Bean
    public DirectExchange listingsExchange() {
        return new DirectExchange(MAIN_EXCHANGE, true, false);
    }

    @Bean
    public Queue listingsMessagesQueue() {
        return QueueBuilder.durable(MAIN_QUEUE)
                .quorum()
                .deliveryLimit(3)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ_QUEUE).build();
    }

    @Bean
    public Binding mainBinding(DirectExchange listingsExchange, Queue listingsMessagesQueue) {
        return BindingBuilder.bind(listingsMessagesQueue)
                .to(listingsExchange)
                .with(MAIN_ROUTING_KEY);
    }

    @Bean
    public Binding deadLetterBinding(DirectExchange deadLetterExchange, Queue deadLetterQueue) {
        return BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setExchange(MAIN_EXCHANGE);
        template.setMessageConverter(messageConverter);
        return template;
    }
}