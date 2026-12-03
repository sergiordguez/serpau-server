package app.serpau.personas.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.serpau.personas.servicio.PersonaServicio;

@RestController
@RequestMapping("/api/personas")
public class PersonaController {

    private final PersonaServicio servicio;

    public PersonaController(PersonaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<PersonaDto> listar() {
        return servicio.listar().stream().map(PersonaDto::de).toList();
    }
}
