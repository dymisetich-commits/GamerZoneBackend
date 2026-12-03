package cl.gamerzone.backend.dto;

public record ErrorResponse(
        String timestamp,
        int status,
        String error,
        String message
) {
}
