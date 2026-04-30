package com.coopbank.transactions.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TransactionEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionEventConsumer.class);

    @RabbitListener(queues = "${app.messaging.queue}")
    public void consume(Map<String, Object> event) {
        log.info("Consumed transaction event for aggregation: {}", event);
    }
}
