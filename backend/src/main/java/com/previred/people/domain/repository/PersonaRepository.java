package com.previred.people.domain.repository;

import com.previred.people.domain.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PersonaRepository extends JpaRepository<Persona, Long> {
  Optional<Persona> findByRut(String rut);
  boolean existsByRut(String rut);
}
