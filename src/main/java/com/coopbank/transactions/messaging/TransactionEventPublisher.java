package com.coopbank.transactions.messaging;

import com.coopbank.transactions.domain.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransactionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public TransactionEventPublisher(RabbitTemplate rabbitTemplate,
                                     @Value("${app.messaging.exchange}") String exchange,
                                     @Value("${app.messaging.routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    public void publish(Transaction transaction) {
        Map<String, Object> event = Map.of(
                "id", transaction.getId().toString(),
                "sourceAccount", transaction.getSourceAccount(),
                "destinationAccount", transaction.getDestinationAccount(),
                "amount", transaction.getAmount(),
                "currency", transaction.getCurrency(),
                "reference", transaction.getReference(),
                "createdAt", transaction.getCreatedAt().toString()
        );
        rabbitTemplate.convertAndSend(exchange, routingKey, event);
        log.info("Published transaction event: reference={}", transaction.getReference());
    }
}
