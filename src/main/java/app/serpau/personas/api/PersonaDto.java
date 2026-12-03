package app.serpau.personas.api;

import app.serpau.personas.dominio.Persona;

public record PersonaDto(int id, String nombre) {

    public static PersonaDto de(Persona persona) {
        return new PersonaDto(persona.getId(), persona.getNombre());
    }
}
