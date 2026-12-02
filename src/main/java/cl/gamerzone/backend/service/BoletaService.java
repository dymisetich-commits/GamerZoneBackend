package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.BoletaCreateRequest;
import cl.gamerzone.backend.dto.BoletaDTO;
import cl.gamerzone.backend.dto.BoletaItemRequest;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.exception.ResourceNotFoundException;
import cl.gamerzone.backend.model.*;
import cl.gamerzone.backend.repository.BoletaRepository;
import cl.gamerzone.backend.repository.ProductoRepository;
import cl.gamerzone.backend.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(
            BoletaRepository boletaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public BoletaDTO crearBoleta(String emailAutenticado, BoletaCreateRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailAutenticado)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado."));

        // Actualizar dirección del usuario si viene en datosEntrega
        usuario.setDireccion(request.datosEntrega().direccion().trim());
        if (request.datosEntrega().region() != null) {
            usuario.setRegion(request.datosEntrega().region());
        }
        if (request.datosEntrega().provincia() != null) {
            usuario.setProvincia(request.datosEntrega().provincia());
        }
        if (request.datosEntrega().comuna() != null) {
            usuario.setComuna(request.datosEntrega().comuna());
        }
        usuarioRepository.save(usuario);

        Boleta boleta = new Boleta();
        boleta.setNumBoleta(generarNumeroBoletaUnico());
        boleta.setFechaEmision(LocalDateTime.now());
        boleta.setEstado(EstadoBoleta.EMITIDA);
        boleta.setUsuario(usuario);
        boleta.setClienteNombre(usuario.getNombre());
        boleta.setClienteEmail(usuario.getEmail());
        boleta.setClienteRut(usuario.getRut() != null && !usuario.getRut().isBlank() ? usuario.getRut() : "Sin R.U.T.");
        boleta.setDireccionEntrega(request.datosEntrega().direccion().trim());
        boleta.setRegionEntrega(request.datosEntrega().region());
        boleta.setProvinciaEntrega(request.datosEntrega().provincia());
        boleta.setComunaEntrega(request.datosEntrega().comuna());

        int total = 0;
        for (BoletaItemRequest itemReq : request.items()) {
            Producto producto = productoRepository.findByIdForUpdate(itemReq.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + itemReq.productoId()));

            int cantidad = itemReq.cantidad();
            if (producto.getStock() < cantidad) {
                throw new BusinessException("Stock insuficiente para \"" + producto.getTitulo()
                        + "\". Disponible: " + producto.getStock());
            }

            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);

            int subtotal;
            try {
                subtotal = Math.multiplyExact(producto.getPrecio(), cantidad);
                total = Math.addExact(total, subtotal);
            } catch (ArithmeticException ex) {
                throw new BusinessException("El monto de la compra supera el máximo permitido.");
            }

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setTituloProducto(producto.getTitulo());
            detalle.setCategoria(producto.getCategoria());
            detalle.setImagen(producto.getImagen());
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);

            boleta.agregarDetalle(detalle);
        }

        int montoNeto = (int) Math.round(total / 1.19);
        int montoIva = total - montoNeto;
        boleta.setTotal(total);
        boleta.setMontoNeto(montoNeto);
        boleta.setMontoIva(montoIva);

        return BoletaDTO.fromEntity(boletaRepository.save(boleta));
    }

    public List<BoletaDTO> listarMisBoletas(String emailAutenticado) {
        return boletaRepository.findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(emailAutenticado).stream()
                .map(BoletaDTO::fromEntity)
                .toList();
    }

    public List<BoletaDTO> listarPorUsuario(Long usuarioId) {
        Usuario u = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        return boletaRepository.findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(u.getEmail()).stream()
                .map(BoletaDTO::fromEntity)
                .toList();
    }

    public List<BoletaDTO> listarTodas(String periodo, String q) {
        String pNorm = periodo != null ? periodo.trim().toLowerCase() : "todos";
        String qNorm = q != null ? q.trim().toLowerCase() : "";
        LocalDate hoy = LocalDate.now();

        return boletaRepository.findAllByOrderByFechaEmisionDesc().stream()
                .filter(b -> coincidePeriodo(b.getFechaEmision(), pNorm, hoy))
                .filter(b -> qNorm.isEmpty() || coincideBusqueda(b, qNorm))
                .map(BoletaDTO::fromEntity)
                .toList();
    }

    @Transactional
    public BoletaDTO devolverBoleta(Long id) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Boleta no encontrada con id: " + id));

        if (boleta.getEstado() != EstadoBoleta.EMITIDA) {
            throw new BusinessException("La boleta #" + boleta.getNumBoleta() + " ya fue devuelta o anulada.");
        }

        boleta.setEstado(EstadoBoleta.DEVUELTA);
        boleta.setFechaDevolucion(LocalDateTime.now());

        for (DetalleBoleta det : boleta.getDetalles()) {
            Producto prod = det.getProducto();
            if (prod != null) {
                prod.setStock(prod.getStock() + det.getCantidad());
                productoRepository.save(prod);
            }
        }

        return BoletaDTO.fromEntity(boletaRepository.save(boleta));
    }

    @Transactional
    public void eliminarBoleta(Long id) {
        if (!boletaRepository.existsById(id)) {
            throw new ResourceNotFoundException("Boleta no encontrada con id: " + id);
        }
        boletaRepository.deleteById(id);
    }

    private long generarNumeroBoletaUnico() {
        long num;
        do {
            num = ThreadLocalRandom.current().nextLong(100000L, 999999L);
        } while (boletaRepository.existsByNumBoleta(num));
        return num;
    }

    private boolean coincidePeriodo(LocalDateTime fecha, String periodo, LocalDate hoy) {
        if ("todos".equals(periodo) || periodo.isEmpty()) {
            return true;
        }
        if ("dia".equals(periodo)) {
            return fecha.toLocalDate().isEqual(hoy);
        }
        if ("mes".equals(periodo)) {
            return fecha.getYear() == hoy.getYear() && fecha.getMonthValue() == hoy.getMonthValue();
        }
        if ("anio".equals(periodo)) {
            return fecha.getYear() == hoy.getYear();
        }
        return true;
    }

    private boolean coincideBusqueda(Boleta b, String q) {
        if (String.valueOf(b.getNumBoleta()).contains(q)) {
            return true;
        }
        if (b.getClienteNombre().toLowerCase().contains(q) || b.getClienteEmail().toLowerCase().contains(q)) {
            return true;
        }
        return b.getDetalles().stream()
                .anyMatch(d -> d.getTituloProducto().toLowerCase().contains(q));
    }
}
