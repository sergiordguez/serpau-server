package app.serpau.deseos.api;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeseoPeticion(
        @NotBlank @Size(max = 200) String titulo,
        @Size(max = 2000) String notas,
        UUID lugarId) {
}
