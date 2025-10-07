package com.previred.people.staging;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.previred.people.domain.model.Persona;
import com.previred.people.staging.model.PersonaStaging;
import com.previred.people.staging.repository.PersonStagingRepository;

@Service
public class StagingService {

    private static final Logger log = LoggerFactory.getLogger(StagingService.class);
    private final PersonStagingRepository repo;

    public StagingService(PersonStagingRepository repo) {
        this.repo = repo;
    }

    @Transactional("stagingTransactionManager")
    public void saveToStaging(Persona person) {
        if (repo.existsByRut(person.getRut())) {
            log.info("Registro ya estaba en staging, RUT={}", person.getRut());
            return;
        }
        repo.save(PersonaStaging.fromPersona(person));
        log.info("Persistido en staging RUT={}", person.getRut());
    }

    @Transactional("stagingTransactionManager")
    public List<PersonaStaging> fetchBatch() {
        return repo.findTop100ByOrderByIdAsc();
    }

    @Transactional("stagingTransactionManager")
    public void delete(PersonaStaging s) {
        repo.delete(s);
    }
}
