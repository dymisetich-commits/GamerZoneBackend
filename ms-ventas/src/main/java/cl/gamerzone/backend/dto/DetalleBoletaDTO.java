package cl.gamerzone.backend.dto;

import cl.gamerzone.backend.model.DetalleBoleta;

public record DetalleBoletaDTO(
        Long id, String codigo, String titulo, String categoria, String imagen,
        Integer cantidad, Integer precio, Integer subtotal
) {
    public static DetalleBoletaDTO fromEntity(DetalleBoleta d) {
        return new DetalleBoletaDTO(
                d.getProductoId() != null ? d.getProductoId() : d.getId(),
                d.getCodigoProducto(), d.getTituloProducto(), d.getCategoria(),
                d.getImagen(), d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()
        );
    }
}
