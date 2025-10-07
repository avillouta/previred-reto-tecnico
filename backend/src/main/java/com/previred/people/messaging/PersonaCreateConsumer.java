package com.previred.people.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static com.previred.people.config.RabbitConfig.PERSONA_CREATE_QUEUE;
import com.previred.people.domain.model.Direccion;
import com.previred.people.domain.model.Persona;
import com.previred.people.domain.repository.PersonaRepository;
import com.previred.people.web.dto.PersonaCreateDTO;

@Component
public class PersonaCreateConsumer {

    private static final Logger logger = LoggerFactory.getLogger(PersonaCreateConsumer.class);
    private final PersonaRepository repository;

    public PersonaCreateConsumer(PersonaRepository repo) {
        this.repository = repo;
    }

    @RabbitListener(queues = PERSONA_CREATE_QUEUE)
    @Transactional
    public void onMessage(PersonaCreateDTO dto) {
        // 1) Validación mínima de payload: si no hay RUT => ACK y no reintentar
        if (dto == null || dto.rut() == null || dto.rut().isBlank()) {
            logger.error("Mensaje inválido: RUT vacío o nulo. ACK sin reintento. payload={}", dto);
            return;
        }

        try {
            String rut = dto.rut().toUpperCase().replace(".", "").replace(" ", "");
            // 2) Idempotencia rápida: si ya existe, ACK
            if (repository.existsByRut(rut)) {
                logger.info("Mensaje duplicado o ya insertado (RUT existe). ACK. rut={}", rut);
                return;
            }

            Persona persona = new Persona();
            persona.setRut(rut);
            persona.setNombre(dto.nombre());
            persona.setApellido(dto.apellido());
            persona.setFechaNacimiento(dto.fechaNacimiento());
            Direccion a = new Direccion(
                    dto.calle(),
                    dto.comuna(),
                    dto.region()
            );
            persona.setDireccion(a);

            repository.save(persona);
            logger.info("Insert OK desde cola. rut={}", rut);

        } catch (DataIntegrityViolationException dup) {
            // 3) Si falló por único (carrera), ACK y no reintentar
            logger.info("Único violado al consumir mensaje, probablemente ya insertado. ACK. causa={}",
                    dup.getMostSpecificCause() != null ? dup.getMostSpecificCause().getMessage() : dup.getMessage());
        } catch (DataAccessException ex) {
            // 4) BD caída u otro problema de acceso: requeue automático
            logger.warn("DB caída al consumir mensaje. Requeue. causa={}", ex.getMessage(), ex);
            throw new RuntimeException("DB down, requeue", ex);
        }
    }
}
