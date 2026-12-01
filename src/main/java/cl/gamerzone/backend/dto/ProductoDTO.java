package cl.gamerzone.backend.dto;

import cl.gamerzone.backend.model.Producto;

public record ProductoDTO(
        Long id,
        String codigo,
        String titulo,
        String nombre,
        String categoria,
        String plataforma,
        Integer precio,
        Integer stock,
        String imagen,
        String descripcion
) {
    public static ProductoDTO fromEntity(Producto p) {
        return new ProductoDTO(
                p.getId(),
                p.getCodigo(),
                p.getTitulo(),
                p.getTitulo(),
                p.getCategoria(),
                p.getPlataforma(),
                p.getPrecio(),
                p.getStock(),
                p.getImagen(),
                p.getDescripcion()
        );
    }
}
