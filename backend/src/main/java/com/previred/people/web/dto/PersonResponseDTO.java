package com.previred.people.web.dto;

import java.time.LocalDate;

public record PersonResponseDTO(
        Long id,
        String rut,
        String nombre,
        String apellido,
        Integer edad,
        LocalDate fechaNacimiento,
        String calle,
        String comuna,
        String region,
        String status
) {
}