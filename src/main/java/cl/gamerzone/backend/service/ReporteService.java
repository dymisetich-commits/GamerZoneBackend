package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.ReporteResumenDTO;
import cl.gamerzone.backend.model.Boleta;
import cl.gamerzone.backend.model.EstadoBoleta;
import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.model.RolUsuario;
import cl.gamerzone.backend.repository.BoletaRepository;
import cl.gamerzone.backend.repository.ProductoRepository;
import cl.gamerzone.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReporteService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public ReporteService(
            BoletaRepository boletaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ReporteResumenDTO obtenerResumen() {
        List<Boleta> boletas = boletaRepository.findAll();
        List<Producto> productos = productoRepository.findAll();
        var usuarios = usuarioRepository.findAll();

        List<Boleta> activas = boletas.stream()
                .filter(b -> b.getEstado() == EstadoBoleta.EMITIDA)
                .toList();

        long totalVentas = activas.stream().mapToLong(Boleta::getTotal).sum();
        long boletasActivas = activas.size();
        long boletasDevueltas = boletas.size() - boletasActivas;
        long ticketPromedio = boletasActivas > 0 ? Math.round((double) totalVentas / boletasActivas) : 0;

        long valorInventario = productos.stream()
                .mapToLong(p -> (long) p.getPrecio() * p.getStock())
                .sum();
        long criticos = productos.stream().filter(p -> p.getStock() <= 5).count();
        long porAgotar = productos.stream().filter(p -> p.getStock() > 5 && p.getStock() <= 15).count();
        long optimos = productos.stream().filter(p -> p.getStock() > 15).count();

        long clientes = usuarios.stream().filter(u -> u.getRol() == RolUsuario.USUARIO).count();
        long admins = usuarios.stream().filter(u -> u.getRol() == RolUsuario.ADMIN).count();

        return new ReporteResumenDTO(
                totalVentas,
                boletasActivas,
                boletasDevueltas,
                ticketPromedio,
                valorInventario,
                productos.size(),
                criticos,
                porAgotar,
                optimos,
                clientes,
                admins
        );
    }
}
