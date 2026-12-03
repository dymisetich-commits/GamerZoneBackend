package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.*;
import cl.gamerzone.backend.exception.*;
import cl.gamerzone.backend.model.*;
import cl.gamerzone.backend.repository.BoletaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BoletaService {
    private final BoletaRepository boletaRepository;
    private final RestClient catalogoClient;
    private final RestClient usuariosClient;

    public BoletaService(
            BoletaRepository boletaRepository,
            RestClient.Builder restClientBuilder,
            @Value("${services.catalogo.url}") String catalogoUrl,
            @Value("${services.usuarios.url}") String usuariosUrl
    ) {
        this.boletaRepository = boletaRepository;
        this.catalogoClient = restClientBuilder.baseUrl(catalogoUrl).build();
        this.usuariosClient = restClientBuilder.baseUrl(usuariosUrl).build();
    }

    @Transactional
    public BoletaDTO crearBoleta(String emailAutenticado, BoletaCreateRequest request) {
        List<Map<String, Object>> usuarios = usuariosClient.get().uri("/api/usuarios")
                .retrieve().body(new ParameterizedTypeReference<>() {});
        Map<String, Object> usuario = usuarios.stream()
                .filter(u -> emailAutenticado.equalsIgnoreCase(String.valueOf(u.get("email"))))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado en ms-usuarios."));

        Boleta boleta = new Boleta();
        boleta.setNumBoleta(generarNumeroBoletaUnico());
        boleta.setFechaEmision(LocalDateTime.now());
        boleta.setEstado(EstadoBoleta.EMITIDA);
        boleta.setUsuarioId(Long.valueOf(String.valueOf(usuario.get("id"))));
        boleta.setClienteNombre(String.valueOf(usuario.get("nombre")));
        boleta.setClienteEmail(emailAutenticado);
        String rut = usuario.get("rut") != null ? String.valueOf(usuario.get("rut")) : "Sin R.U.T.";
        boleta.setClienteRut(!rut.isBlank() ? rut : "Sin R.U.T.");
        boleta.setDireccionEntrega(request.datosEntrega().direccion().trim());
        boleta.setRegionEntrega(request.datosEntrega().region());
        boleta.setProvinciaEntrega(request.datosEntrega().provincia());
        boleta.setComunaEntrega(request.datosEntrega().comuna());

        int total = 0;
        for (BoletaItemRequest itemReq : request.items()) {
            Map<String, Object> prod;
            try {
                prod = catalogoClient.post()
                        .uri("/api/productos/{id}/descontar-stock?cantidad={c}", itemReq.productoId(), itemReq.cantidad())
                        .retrieve().body(new ParameterizedTypeReference<>() {});
            } catch (Exception ex) {
                throw new BusinessException("No fue posible reservar stock en ms-catalogo para producto ID: " + itemReq.productoId());
            }

            int precio = Integer.parseInt(String.valueOf(prod.get("precio")));
            int subtotal = Math.multiplyExact(precio, itemReq.cantidad());
            total = Math.addExact(total, subtotal);

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProductoId(itemReq.productoId());
            detalle.setCodigoProducto(String.valueOf(prod.get("codigo")));
            detalle.setTituloProducto(String.valueOf(prod.get("titulo")));
            detalle.setCategoria(String.valueOf(prod.get("categoria")));
            detalle.setImagen(String.valueOf(prod.get("imagen")));
            detalle.setCantidad(itemReq.cantidad());
            detalle.setPrecioUnitario(precio);
            detalle.setSubtotal(subtotal);
            boleta.agregarDetalle(detalle);
        }

        int montoNeto = (int) Math.round(total / 1.19);
        boleta.setTotal(total);
        boleta.setMontoNeto(montoNeto);
        boleta.setMontoIva(total - montoNeto);
        return BoletaDTO.fromEntity(boletaRepository.save(boleta));
    }

    public List<BoletaDTO> listarMisBoletas(String email) {
        return boletaRepository.findByClienteEmailIgnoreCaseOrderByFechaEmisionDesc(email).stream().map(BoletaDTO::fromEntity).toList();
    }

    public List<BoletaDTO> listarPorUsuario(Long usuarioId) {
        return boletaRepository.findAllByOrderByFechaEmisionDesc().stream()
                .filter(b -> usuarioId.equals(b.getUsuarioId())).map(BoletaDTO::fromEntity).toList();
    }

    public List<BoletaDTO> listarTodas(String periodo, String q) {
        String pNorm = periodo != null ? periodo.trim().toLowerCase() : "todos";
        String qNorm = q != null ? q.trim().toLowerCase() : "";
        LocalDate hoy = LocalDate.now();
        return boletaRepository.findAllByOrderByFechaEmisionDesc().stream()
                .filter(b -> coincidePeriodo(b.getFechaEmision(), pNorm, hoy))
                .filter(b -> qNorm.isEmpty() || String.valueOf(b.getNumBoleta()).contains(qNorm)
                        || b.getClienteNombre().toLowerCase().contains(qNorm)
                        || b.getClienteEmail().toLowerCase().contains(qNorm))
                .map(BoletaDTO::fromEntity).toList();
    }

    @Transactional
    public BoletaDTO devolverBoleta(Long id) {
        Boleta boleta = boletaRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Boleta no encontrada: " + id));
        if (boleta.getEstado() != EstadoBoleta.EMITIDA) throw new BusinessException("La boleta ya fue devuelta o anulada.");
        boleta.setEstado(EstadoBoleta.DEVUELTA);
        boleta.setFechaDevolucion(LocalDateTime.now());
        for (DetalleBoleta det : boleta.getDetalles()) {
            if (det.getProductoId() != null) {
                try {
                    catalogoClient.post().uri("/api/productos/{id}/restituir-stock?cantidad={c}", det.getProductoId(), det.getCantidad()).retrieve().toBodilessEntity();
                } catch (Exception ignored) { }
            }
        }
        return BoletaDTO.fromEntity(boletaRepository.save(boleta));
    }

    @Transactional
    public void eliminarBoleta(Long id) {
        if (!boletaRepository.existsById(id)) throw new ResourceNotFoundException("Boleta no encontrada: " + id);
        boletaRepository.deleteById(id);
    }

    private long generarNumeroBoletaUnico() {
        long num; do { num = ThreadLocalRandom.current().nextLong(100000L, 999999L); } while (boletaRepository.existsByNumBoleta(num));
        return num;
    }

    private boolean coincidePeriodo(LocalDateTime f, String p, LocalDate hoy) {
        if ("dia".equals(p)) return f.toLocalDate().isEqual(hoy);
        if ("mes".equals(p)) return f.getYear() == hoy.getYear() && f.getMonthValue() == hoy.getMonthValue();
        if ("anio".equals(p)) return f.getYear() == hoy.getYear();
        return true;
    }
}
