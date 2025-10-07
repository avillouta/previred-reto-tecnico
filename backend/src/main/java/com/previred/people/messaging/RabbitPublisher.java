package com.previred.people.messaging;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import static com.previred.people.config.RabbitConfig.PERSONA_CREATE_RK;
import static com.previred.people.config.RabbitConfig.PERSONA_EXCHANGE;
import com.previred.people.web.dto.PersonaCreateDTO;

@Component
public class RabbitPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitPublisher.class);
    private final RabbitTemplate rabbit;

    public RabbitPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publishPersonCreate(PersonaCreateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("PersonCreateDTO no puede ser null");
        }

        try {
            rabbit.convertAndSend(PERSONA_EXCHANGE, PERSONA_CREATE_RK, dto, msg -> {
                MessageProperties mp = msg.getMessageProperties();
                mp.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                mp.setHeader("x-event", "person.create");
                mp.setHeader("x-rut", dto.rut());
                mp.setCorrelationId(UUID.randomUUID().toString());
                return msg;
            });
            log.info("Evento encolado OK: exchange='{}' rk='{}' rut={}", PERSONA_EXCHANGE, PERSONA_CREATE_RK, dto.rut());
        } catch (AmqpException ex) {
            log.error("[RABBIT] Error publicando evento person.create rut={}: {}", dto.rut(), ex.getMessage(), ex);
            // aquí podrías persistir a una “outbox” (staging) si quieres tolerancia a fallas de Rabbit
            throw ex;
        }
    }
}
