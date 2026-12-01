package cl.gamerzone.backend.dto;

import cl.gamerzone.backend.model.Boleta;

import java.time.format.DateTimeFormatter;
import java.util.List;

public record BoletaDTO(
        Long id,
        Long numBoleta,
        String fechaISO,
        String fecha,
        String hora,
        String estado,
        String usuario,
        String cliente,
        String email,
        String rut,
        Integer montoNeto,
        Integer montoIva,
        Integer total,
        String fechaDevolucion,
        DatosEntregaDTO datosEntrega,
        List<DetalleBoletaDTO> productos
) {
    private static final DateTimeFormatter FECHA_CL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter HORA_CL = DateTimeFormatter.ofPattern("HH:mm");

    public static BoletaDTO fromEntity(Boleta b) {
        String fechaDevolucionStr = b.getFechaDevolucion() != null
                ? b.getFechaDevolucion().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                : null;

        return new BoletaDTO(
                b.getId(),
                b.getNumBoleta(),
                b.getFechaEmision().toString(),
                b.getFechaEmision().format(FECHA_CL),
                b.getFechaEmision().format(HORA_CL),
                b.getEstado().getEtiqueta(),
                b.getClienteNombre(),
                b.getClienteNombre(),
                b.getClienteEmail(),
                b.getClienteRut(),
                b.getMontoNeto(),
                b.getMontoIva(),
                b.getTotal(),
                fechaDevolucionStr,
                new DatosEntregaDTO(
                        b.getDireccionEntrega(),
                        b.getRegionEntrega(),
                        b.getProvinciaEntrega(),
                        b.getComunaEntrega(),
                        b.getClienteEmail(),
                        b.getClienteRut()
                ),
                b.getDetalles().stream().map(DetalleBoletaDTO::fromEntity).toList()
        );
    }
}
