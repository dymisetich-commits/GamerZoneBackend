package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CambioRolRequest(
        @NotBlank(message = "El rol es obligatorio")
        String rol
) {
}
