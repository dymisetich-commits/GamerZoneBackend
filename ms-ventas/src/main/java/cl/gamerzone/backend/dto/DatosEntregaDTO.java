package cl.gamerzone.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record DatosEntregaDTO(
        @NotBlank(message = "La dirección de entrega es obligatoria")
        String direccion,
        String region,
        String provincia,
        String comuna,
        String email,
        String rut
) {
}
