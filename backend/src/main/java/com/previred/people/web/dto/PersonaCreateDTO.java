package com.previred.people.web.dto;

import java.time.LocalDate;

import com.previred.people.web.validation.Rut;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past; 

public record PersonaCreateDTO(
        @NotBlank(message = "El RUT es obligatorio")
        @Rut
        String rut,

        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        String apellido,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
        LocalDate fechaNacimiento,

        @NotBlank(message = "La calle es obligatoria")
        String calle,

        @NotBlank(message = "La comuna es obligatoria")
        String comuna,

        @NotBlank(message = "La región es obligatoria")
        String region
) {
    
}