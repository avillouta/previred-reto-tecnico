package com.previred.people.staging;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.previred.people.domain.model.Persona;
import com.previred.people.domain.repository.PersonaRepository;
import com.previred.people.staging.model.PersonaStaging;

@ConditionalOnProperty(value = "staging.enabled", havingValue = "true")
@Component
public class StagingFlushJob {

    private static final Logger log = LoggerFactory.getLogger(StagingFlushJob.class);
    private final StagingService staging;
    private final PersonaRepository personRepo;

    public StagingFlushJob(StagingService staging, PersonaRepository personRepo) {
        this.staging = staging;
        this.personRepo = personRepo;
    }

    @Value("${staging.flush-ms:10000}")
    private long flushMs;

    @Scheduled(fixedDelayString = "${staging.flush-ms:10000}")
    public void flush() {
        List<PersonaStaging> batch = staging.fetchBatch();
        if (batch.isEmpty()) {
            return;
        }
        log.info("Intentando flush de {} registros desde staging", batch.size());
        for (PersonaStaging pStaging : batch) {
            try {
                Persona persona = pStaging.toPersona();
                personRepo.save(persona);
                staging.delete(pStaging);
                log.info("Flush OK RUT={}", pStaging.getRut());
            } catch (DataAccessException ex) {
                log.warn("BD primaria aún no disponible. Abortando ciclo de flush. {}", ex.getMessage());
                break; // no seguir martillando
            } catch (Exception e) {
                log.error("Error no esperado al hacer flush de RUT={}: {}", pStaging.getRut(), e.getMessage());
            }
        }
    }
}
