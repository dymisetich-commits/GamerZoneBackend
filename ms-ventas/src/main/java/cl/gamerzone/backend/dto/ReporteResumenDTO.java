package cl.gamerzone.backend.dto;

public record ReporteResumenDTO(
        long totalVentas,
        long boletasActivas,
        long boletasDevueltas,
        long ticketPromedio,
        long valorInventario,
        long totalProductos,
        long productosCriticos,
        long productosPorAgotar,
        long productosOptimos,
        long totalClientes,
        long totalAdmins
) {
}
