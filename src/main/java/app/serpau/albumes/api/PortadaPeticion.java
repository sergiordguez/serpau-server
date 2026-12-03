package app.serpau.albumes.api;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record PortadaPeticion(@NotNull UUID fotoId) {
}
