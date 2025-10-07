package com.previred.people.web.controller;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.previred.people.domain.model.Direccion;
import com.previred.people.domain.model.Persona;
import com.previred.people.domain.repository.PersonaRepository;
import com.previred.people.service.PersonService;
import com.previred.people.web.dto.PersonResponseDTO;
import com.previred.people.web.dto.PersonaCreateDTO;
import com.previred.people.web.dto.PersonaUpdateDTO;
import com.previred.people.web.error.StagedPersistenceException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/persons")
public class PersonController {

    private final PersonService svc;
    private final PersonaRepository repo;

    public PersonController(PersonService svc, PersonaRepository repo) {
        this.svc = svc;
        this.repo = repo;
    }

    @GetMapping
    public List<PersonResponseDTO> list() {
        return repo.findAll()
                .stream()
                .map(p -> toDto(p, "OK"))
                .toList();
    }

    @PostMapping
    public ResponseEntity<PersonResponseDTO> create(@RequestBody @Valid PersonaCreateDTO dto) {
        try {
            Persona p = svc.create(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDto(p, "OK"));
        } catch (StagedPersistenceException ex) {
            Persona p = ex.getPersona();
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .header("X-Staged", "true")
                    .body(toDto(p, "STAGED"));
        }
    }

    private PersonResponseDTO toDto(Persona persona, String status) {
        Long id = persona.getId();
        String rut = persona.getRut();
        String nombre = persona.getNombre();
        String apellido = persona.getApellido();
        LocalDate fechaNacimiento = persona.getFechaNacimiento();
        Integer edad = calcEdadSafe(fechaNacimiento);

        Direccion direccion = persona.getDireccion();
        String calle = direccion != null ? direccion.calle() : null;
        String comuna = direccion != null ? direccion.comuna() : null;
        String region = direccion != null ? direccion.region() : null;

        return new PersonResponseDTO(
                id, rut, nombre, apellido, edad,
                fechaNacimiento, calle, comuna, region,
                status
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonResponseDTO> update(@PathVariable Long id, @RequestBody @Valid PersonaUpdateDTO dto) {
        try {
            Persona p = svc.update(id, dto);
            return ResponseEntity.ok(toDto(p, "OK"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        try {
            svc.delete(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private Integer calcEdadSafe(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return null;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
}
