package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PerfilUpdateRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo inválido")
        String email,
        String password,
        String direccion,
        String region,
        String provincia,
        String comuna
) {
}
