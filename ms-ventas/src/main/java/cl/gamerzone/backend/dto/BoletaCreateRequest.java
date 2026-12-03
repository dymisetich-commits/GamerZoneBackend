package cl.gamerzone.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BoletaCreateRequest(
        @NotEmpty(message = "El carrito no puede estar vacío")
        @Valid
        List<BoletaItemRequest> items,
        @NotNull(message = "Los datos de entrega son obligatorios")
        @Valid
        DatosEntregaDTO datosEntrega
) {
}
