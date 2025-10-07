package com.previred.people.web.mapper;

import org.springframework.stereotype.Component;

import com.previred.people.domain.model.Direccion;
import com.previred.people.domain.model.Persona;
import com.previred.people.web.dto.PersonaCreateDTO;

@Component
public class PersonMapper {

    public Persona toEntity(PersonaCreateDTO dto) {
        Persona persona = new Persona();
        
        
        persona.setRut(dto.rut());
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
    
}