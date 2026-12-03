package cl.gamerzone.backend.dto;

import cl.gamerzone.backend.model.DetalleBoleta;

public record DetalleBoletaDTO(
        Long id,
        Long productoId,
        String codigo,
        String titulo,
        String nombre,
        String categoria,
        String imagen,
        Integer cantidad,
        Integer precio,
        Integer subtotal
) {
    public static DetalleBoletaDTO fromEntity(DetalleBoleta d) {
        return new DetalleBoletaDTO(
                d.getId(),
                d.getProducto() != null ? d.getProducto().getId() : null,
                d.getCodigoProducto(),
                d.getTituloProducto(),
                d.getTituloProducto(),
                d.getCategoria(),
                d.getImagen(),
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getSubtotal()
        );
    }
}
