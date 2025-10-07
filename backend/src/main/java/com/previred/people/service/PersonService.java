package com.previred.people.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.NoSuchElementException;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.previred.people.domain.model.Direccion;
import com.previred.people.domain.model.Persona;
import com.previred.people.domain.repository.PersonaRepository;
import com.previred.people.messaging.RabbitPublisher;
import com.previred.people.staging.StagingService;
import com.previred.people.web.dto.PersonaCreateDTO;
import com.previred.people.web.dto.PersonaUpdateDTO;
import com.previred.people.web.error.StagedPersistenceException;

@Service
public class PersonService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PersonService.class);

    private final PersonaRepository repo;
    private final StagingService stagingService;
    private final RabbitPublisher publisher;

    public PersonService(PersonaRepository repo,
            StagingService stagingService,
            RabbitPublisher publisher) {
        this.repo = repo;
        this.stagingService = stagingService;
        this.publisher = publisher;
    }

    @Transactional
    public Persona create(PersonaCreateDTO dto) {
        String rut = normalize(dto.rut());
        if (repo.existsByRut(rut)) {
            throw new IllegalArgumentException("RUT ya registrado");
        }

        Persona persona = toEntity(dto, rut);

        try {
            log.debug("Persistiendo persona RUT={} nombre={} {}", rut, dto.nombre(), dto.apellido());
            return repo.save(persona);
        } catch (DataAccessException ex) {
            log.warn("BD primaria no disponible. Enviando a staging. Causa={}", ex.getMessage());
            stagingService.saveToStaging(persona);
            try {
                publisher.publishPersonCreate(dto);
            } catch (Exception pubEx) {
                log.warn("No se pudo encolar en Rabbit: {}", pubEx.getMessage());
            }
            throw new StagedPersistenceException(persona);
        }
    }

    private Persona toEntity(PersonaCreateDTO dto, String rut) {
        Persona persona = new Persona();
        persona.setRut(rut);
        persona.setNombre(dto.nombre());
        persona.setApellido(dto.apellido());
        persona.setFechaNacimiento(dto.fechaNacimiento());

        Direccion direccion = new Direccion(
                dto.calle(),
                dto.comuna(),
                dto.region()
        );

        persona.setDireccion(direccion);

        return persona;
    }

    private String normalize(String rut) {
        return rut.toUpperCase().replace(".", "").replace(" ", "");
    }

    public int ageFrom(LocalDate birth) {
        return Period.between(birth, LocalDate.now()).getYears();
    }

    @Transactional
    public Persona update(Long id, PersonaUpdateDTO dto) {
        Persona persona = repo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Persona no encontrada con ID: " + id));

        persona.setNombre(dto.nombre());
        persona.setApellido(dto.apellido());
        persona.setFechaNacimiento(dto.fechaNacimiento());
        Direccion direccion = new Direccion(
                dto.calle(),
                dto.comuna(),
                dto.region()
        );
        persona.setDireccion(direccion);

        log.debug("Actualizando persona ID={}", id);
        return repo.save(persona);
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new NoSuchElementException("Persona no encontrada con ID: " + id);
        }
        log.debug("Eliminando persona ID={}", id);
        repo.deleteById(id);
    }
}