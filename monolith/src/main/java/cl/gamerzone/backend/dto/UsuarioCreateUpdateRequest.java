package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UsuarioCreateUpdateRequest(
        @NotBlank(message = "El R.U.T. es obligatorio")
        String rut,
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo inválido")
        String email,
        String direccion,
        String region,
        String provincia,
        String comuna,
        Boolean bloqueado,
        String rol,
        String password
) {
}
