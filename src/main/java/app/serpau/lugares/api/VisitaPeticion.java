package app.serpau.lugares.api;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VisitaPeticion(@NotNull LocalDate fecha, @Size(max = 2000) String nota) {
}
