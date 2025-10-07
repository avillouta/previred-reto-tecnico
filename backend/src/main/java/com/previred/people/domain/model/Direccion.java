package com.previred.people.domain.model;

import jakarta.persistence.Embeddable;

@Embeddable
public record Direccion(
        String calle,
        String comuna,
        String region) {

    public Direccion() {
        this(null, null, null);
    }
}