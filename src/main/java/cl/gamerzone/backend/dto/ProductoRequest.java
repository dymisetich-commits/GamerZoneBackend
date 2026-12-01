package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductoRequest(
        String codigo,
        @NotBlank(message = "El título del juego es obligatorio")
        String titulo,
        @NotBlank(message = "La categoría es obligatoria")
        String categoria,
        @NotBlank(message = "La plataforma es obligatoria")
        String plataforma,
        @NotNull(message = "El precio es obligatorio")
        @Min(value = 0, message = "El precio no puede ser negativo")
        Integer precio,
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,
        @NotBlank(message = "La URL de imagen es obligatoria")
        String imagen,
        @NotBlank(message = "La descripción es obligatoria")
        String descripcion
) {
}
