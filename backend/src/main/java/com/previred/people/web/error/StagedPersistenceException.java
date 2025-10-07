package com.previred.people.web.error;

import com.previred.people.domain.model.Persona;

public class StagedPersistenceException extends RuntimeException {

    private final transient Persona persona;

    public StagedPersistenceException(Persona persona) {
        super("Persisted to staging (primary DB unavailable)");
        this.persona = persona;
    }

    public Persona getPersona() {
        return persona;
    }
}
