package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.ReporteResumenDTO;
import cl.gamerzone.backend.model.Boleta;
import cl.gamerzone.backend.model.EstadoBoleta;
import cl.gamerzone.backend.repository.BoletaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ReporteService {
    private final BoletaRepository boletaRepository;
    private final RestClient catalogoClient;
    private final RestClient usuariosClient;

    public ReporteService(
            BoletaRepository boletaRepository,
            RestClient.Builder restClientBuilder,
            @Value("${services.catalogo.url}") String catalogoUrl,
            @Value("${services.usuarios.url}") String usuariosUrl
    ) {
        this.boletaRepository = boletaRepository;
        this.catalogoClient = restClientBuilder.baseUrl(catalogoUrl).build();
        this.usuariosClient = restClientBuilder.baseUrl(usuariosUrl).build();
    }

    public ReporteResumenDTO obtenerResumen() {
        List<Boleta> boletas = boletaRepository.findAll();
        List<Map<String, Object>> productos = catalogoClient.get().uri("/api/productos").retrieve().body(new ParameterizedTypeReference<>() {});
        List<Map<String, Object>> usuarios = usuariosClient.get().uri("/api/usuarios").retrieve().body(new ParameterizedTypeReference<>() {});

        List<Boleta> activas = boletas.stream().filter(b -> b.getEstado() == EstadoBoleta.EMITIDA).toList();
        long totalVentas = activas.stream().mapToLong(Boleta::getTotal).sum();
        long ticketPromedio = !activas.isEmpty() ? Math.round((double) totalVentas / activas.size()) : 0;

        long valorInventario = productos.stream().mapToLong(p -> Long.parseLong(String.valueOf(p.get("precio"))) * Long.parseLong(String.valueOf(p.get("stock")))).sum();
        long criticos = productos.stream().filter(p -> Integer.parseInt(String.valueOf(p.get("stock"))) <= 5).count();
        long porAgotar = productos.stream().filter(p -> { int s = Integer.parseInt(String.valueOf(p.get("stock"))); return s > 5 && s <= 10; }).count();
        long optimos = productos.size() - criticos - porAgotar;

        long totalAdmins = usuarios.stream().filter(u -> "admin".equalsIgnoreCase(String.valueOf(u.get("rol")))).count();
        long totalClientes = usuarios.size() - totalAdmins;

        return new ReporteResumenDTO(totalVentas, activas.size(), boletas.size() - activas.size(), ticketPromedio,
                valorInventario, productos.size(), criticos, porAgotar, optimos, totalClientes, totalAdmins);
    }
}
