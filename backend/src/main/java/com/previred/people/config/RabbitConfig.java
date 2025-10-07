package com.previred.people.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // Constantes utilizadas en RabbitPublisher y Consumer
    public static final String PERSONA_EXCHANGE = "previred.persona.exchange";
    public static final String PERSONA_CREATE_QUEUE = "persona.create.queue";
    public static final String PERSONA_CREATE_RK = "persona.create";

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(PERSONA_EXCHANGE);
    }

    @Bean
    public Queue personaCreateQueue() {
        return new Queue(PERSONA_CREATE_QUEUE, true);
    }

    @Bean
    public Binding binding(Queue personaCreateQueue, TopicExchange exchange) {
        return BindingBuilder.bind(personaCreateQueue)
                .to(exchange)
                .with(PERSONA_CREATE_RK);
    }
}