package app.serpau.deseos.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record CumplirPeticion(@NotNull LocalDate fecha) {
}
