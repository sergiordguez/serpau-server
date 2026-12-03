package app.serpau.albumes.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import app.serpau.albumes.servicio.AlbumServicio;

@RestController
@RequestMapping("/api/fotos")
public class FotoController {

    private final AlbumServicio servicio;

    public FotoController(AlbumServicio servicio) {
        this.servicio = servicio;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable UUID id) {
        servicio.eliminarFoto(id);
    }
}
