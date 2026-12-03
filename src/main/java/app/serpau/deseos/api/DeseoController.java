package app.serpau.deseos.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.serpau.deseos.dominio.EstadoDeseo;
import app.serpau.deseos.servicio.DeseoServicio;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/deseos")
public class DeseoController {

    private final DeseoServicio servicio;

    public DeseoController(DeseoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DeseoDto> listar(@RequestParam(required = false) EstadoDeseo estado) {
        return servicio.listar(estado);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeseoDto crear(@Valid @RequestBody DeseoPeticion peticion) {
        return servicio.crear(peticion);
    }

    @PutMapping("/{id}")
    public DeseoDto actualizar(@PathVariable UUID id, @Valid @RequestBody DeseoPeticion peticion) {
        return servicio.actualizar(id, peticion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        servicio.eliminar(id);
    }

    @PostMapping("/{id}/cumplir")
    public DeseoDto cumplir(@PathVariable UUID id, @Valid @RequestBody CumplirPeticion peticion) {
        return servicio.cumplir(id, peticion.fecha());
    }

    @PostMapping("/{id}/reabrir")
    public DeseoDto reabrir(@PathVariable UUID id) {
        return servicio.reabrir(id);
    }
}
