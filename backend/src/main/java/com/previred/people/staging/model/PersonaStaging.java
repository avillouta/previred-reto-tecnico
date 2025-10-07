package com.previred.people.staging.model;

import java.time.Instant;
import java.time.LocalDate;

import com.previred.people.domain.model.Direccion;
import com.previred.people.domain.model.Persona;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "persona_staging")
public class PersonaStaging {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rut;
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;
    private String calle;
    private String comuna;
    private String region;

    private Instant createdAt = Instant.now();

    public static PersonaStaging fromPersona(Persona persona) {
        PersonaStaging staging = new PersonaStaging();
        staging.rut = persona.getRut();
        staging.nombre = persona.getNombre();
        staging.apellido = persona.getApellido();
        staging.fechaNacimiento = persona.getFechaNacimiento();
        if (persona.getDireccion() != null) {
            staging.calle = persona.getDireccion().calle();
            staging.comuna = persona.getDireccion().comuna();
            staging.region = persona.getDireccion().region();
        }
        return staging;
    }

    public Persona toPersona() {
        Persona persona = new Persona();
        persona.setRut(this.rut);
        persona.setNombre(this.nombre);
        persona.setApellido(this.apellido);
        persona.setFechaNacimiento(this.fechaNacimiento);
        Direccion direccion = new Direccion(
                this.calle,
                this.comuna,
                this.region);

        persona.setDireccion(direccion);
        return persona;
    }

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate f) {
        this.fechaNacimiento = f;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String c) {
        this.calle = c;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String c) {
        this.comuna = c;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String r) {
        this.region = r;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant t) {
        this.createdAt = t;
    }
}
