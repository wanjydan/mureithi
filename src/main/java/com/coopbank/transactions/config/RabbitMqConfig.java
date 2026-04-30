package com.coopbank.transactions.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public DirectExchange transactionExchange(@Value("${app.messaging.exchange}") String exchange) {
        return new DirectExchange(exchange, true, false);
    }

    @Bean
    public Queue transactionQueue(@Value("${app.messaging.queue}") String queue) {
        return new Queue(queue, true);
    }

    @Bean
    public Binding transactionBinding(Queue transactionQueue,
                                      DirectExchange transactionExchange,
                                      @Value("${app.messaging.routing-key}") String routingKey) {
        return BindingBuilder.bind(transactionQueue).to(transactionExchange).with(routingKey);
    }
}
