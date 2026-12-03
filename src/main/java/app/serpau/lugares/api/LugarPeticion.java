package app.serpau.lugares.api;

import app.serpau.lugares.dominio.Categoria;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LugarPeticion(
        @NotBlank @Size(max = 200) String nombre,
        @NotNull Categoria categoria,
        @Size(max = 300) String direccion,
        @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitud,
        @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitud) {
}
