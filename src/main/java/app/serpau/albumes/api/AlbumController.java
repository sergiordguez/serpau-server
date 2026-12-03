package app.serpau.albumes.api;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.serpau.albumes.servicio.AlbumServicio;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/albumes")
public class AlbumController {

    private final AlbumServicio servicio;

    public AlbumController(AlbumServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<AlbumResumenDto> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlbumResumenDto crear(@Valid @RequestBody AlbumPeticion peticion) {
        return servicio.crear(peticion);
    }

    @GetMapping("/{id}")
    public AlbumDetalleDto obtener(@PathVariable UUID id) {
        return servicio.obtener(id);
    }

    @PutMapping("/{id}")
    public AlbumResumenDto actualizar(@PathVariable UUID id, @Valid @RequestBody AlbumPeticion peticion) {
        return servicio.actualizar(id, peticion);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        servicio.eliminar(id);
    }

    @PutMapping("/{id}/portada")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPortada(@PathVariable UUID id, @Valid @RequestBody PortadaPeticion peticion) {
        servicio.cambiarPortada(id, peticion.fotoId());
    }

    @PostMapping("/{id}/fotos/subidas")
    @ResponseStatus(HttpStatus.CREATED)
    public SubidaDto prepararSubida(@PathVariable UUID id) {
        return servicio.prepararSubida(id);
    }

    @PostMapping("/{id}/fotos")
    @ResponseStatus(HttpStatus.CREATED)
    public FotoDto registrarFoto(@PathVariable UUID id, @Valid @RequestBody FotoPeticion peticion) {
        return servicio.registrarFoto(id, peticion);
    }
}
