package app.serpau.personas.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.serpau.compartido.error.NoEncontradoException;
import app.serpau.personas.dominio.Persona;
import app.serpau.personas.repositorio.PersonaRepositorio;

@Service
@Transactional(readOnly = true)
public class PersonaServicio {

    private final PersonaRepositorio personas;

    public PersonaServicio(PersonaRepositorio personas) {
        this.personas = personas;
    }

    public List<Persona> listar() {
        return personas.findAllByOrderByIdAsc();
    }

    public Persona obtener(Short id) {
        return personas.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la persona " + id));
    }
}
