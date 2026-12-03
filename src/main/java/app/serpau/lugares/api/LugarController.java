package app.serpau.lugares.api;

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

import app.serpau.lugares.dominio.Categoria;
import app.serpau.lugares.servicio.LugarServicio;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lugares")
public class LugarController {

    private final LugarServicio servicio;

    public LugarController(LugarServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<LugarResumenDto> listar(@RequestParam(required = false) Categoria categoria) {
        return servicio.listar(categoria);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LugarResumenDto crear(@Valid @RequestBody LugarPeticion peticion) {
        return servicio.crear(peticion);
    }

    @GetMapping("/{id}")
    public LugarDetalleDto obtener(@PathVariable UUID id) {
        return servicio.obtener(id);
    }

    @PutMapping("/{id}")
    public LugarResumenDto actualizar(@PathVariable UUID id, @Valid @RequestBody LugarPeticion peticion) {
        return servicio.actualizar(id, peticion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        servicio.eliminar(id);
    }

    @PostMapping("/{id}/visitas")
    @ResponseStatus(HttpStatus.CREATED)
    public VisitaDto crearVisita(@PathVariable UUID id, @Valid @RequestBody VisitaPeticion peticion) {
        return servicio.crearVisita(id, peticion);
    }
}
