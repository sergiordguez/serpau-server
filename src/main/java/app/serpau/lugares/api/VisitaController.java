package app.serpau.lugares.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.serpau.lugares.servicio.LugarServicio;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/visitas")
public class VisitaController {

    private final LugarServicio servicio;

    public VisitaController(LugarServicio servicio) {
        this.servicio = servicio;
    }

    @PutMapping("/{id}")
    public VisitaDto editar(@PathVariable UUID id, @Valid @RequestBody VisitaPeticion peticion) {
        return servicio.editarVisita(id, peticion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        servicio.eliminarVisita(id);
    }

    @PutMapping("/{id}/resenas/{personaId}")
    public ResenaDto guardarResena(@PathVariable UUID id, @PathVariable short personaId,
            @Valid @RequestBody ResenaPeticion peticion) {
        return servicio.guardarResena(id, personaId, peticion);
    }

    @DeleteMapping("/{id}/resenas/{personaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarResena(@PathVariable UUID id, @PathVariable short personaId) {
        servicio.eliminarResena(id, personaId);
    }
}
