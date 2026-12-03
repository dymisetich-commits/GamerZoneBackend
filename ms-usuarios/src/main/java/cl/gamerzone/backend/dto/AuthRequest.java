package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank(message = "El usuario o correo es obligatorio")
        String identificador,
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
