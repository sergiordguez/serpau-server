package app.serpau.albumes.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AlbumPeticion(
        @NotBlank @Size(max = 120) String titulo,
        @Size(max = 2000) String descripcion,
        LocalDate fecha) {
}
