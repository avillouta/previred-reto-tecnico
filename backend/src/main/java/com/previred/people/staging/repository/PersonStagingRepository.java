package com.previred.people.staging.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.previred.people.staging.model.PersonaStaging;

public interface PersonStagingRepository extends JpaRepository<PersonaStaging, Long> {

    List<PersonaStaging> findTop100ByOrderByIdAsc();

    boolean existsByRut(String rut);
}
