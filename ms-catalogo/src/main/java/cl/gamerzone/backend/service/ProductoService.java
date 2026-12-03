package cl.gamerzone.backend.service;

import cl.gamerzone.backend.dto.ProductoDTO;
import cl.gamerzone.backend.dto.ProductoRequest;
import cl.gamerzone.backend.exception.BusinessException;
import cl.gamerzone.backend.exception.ResourceNotFoundException;
import cl.gamerzone.backend.model.Producto;
import cl.gamerzone.backend.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<ProductoDTO> listar(String categoria, String q) {
        String catNorm = categoria != null ? categoria.trim().toLowerCase() : "";
        String qNorm = q != null ? q.trim().toLowerCase() : "";

        return productoRepository.findAll().stream()
                .filter(p -> catNorm.isEmpty() || "todas".equals(catNorm)
                        || p.getCategoria().trim().toLowerCase().equals(catNorm))
                .filter(p -> qNorm.isEmpty()
                        || p.getTitulo().toLowerCase().contains(qNorm)
                        || p.getCategoria().toLowerCase().contains(qNorm)
                        || p.getPlataforma().toLowerCase().contains(qNorm)
                        || p.getDescripcion().toLowerCase().contains(qNorm)
                        || p.getCodigo().toLowerCase().contains(qNorm))
                .map(ProductoDTO::fromEntity)
                .toList();
    }

    public ProductoDTO obtenerPorId(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return ProductoDTO.fromEntity(p);
    }

    public ProductoDTO crear(ProductoRequest req) {
        String codigo = (req.codigo() != null && !req.codigo().isBlank())
                ? req.codigo().trim().toUpperCase()
                : String.format("GZ-%04d", productoRepository.count() + 1);

        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Ya existe un producto con el cÃ³digo: " + codigo);
        }

        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setTitulo(req.titulo().trim());
        p.setCategoria(req.categoria().trim());
        p.setPlataforma(req.plataforma().trim());
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        p.setImagen(req.imagen().trim());
        p.setDescripcion(req.descripcion().trim());

        return ProductoDTO.fromEntity(productoRepository.save(p));
    }

    public ProductoDTO actualizar(Long id, ProductoRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        if (req.codigo() != null && !req.codigo().isBlank()) {
            String nuevoCodigo = req.codigo().trim().toUpperCase();
            if (!nuevoCodigo.equalsIgnoreCase(p.getCodigo())
                    && productoRepository.existsByCodigoIgnoreCase(nuevoCodigo)) {
                throw new BusinessException("Ya existe otro producto con el cÃ³digo: " + nuevoCodigo);
            }
            p.setCodigo(nuevoCodigo);
        }

        p.setTitulo(req.titulo().trim());
        p.setCategoria(req.categoria().trim());
        p.setPlataforma(req.plataforma().trim());
        p.setPrecio(req.precio());
        p.setStock(req.stock());
        p.setImagen(req.imagen().trim());
        p.setDescripcion(req.descripcion().trim());

        return ProductoDTO.fromEntity(productoRepository.save(p));
    }

    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
    }
    public ProductoDTO ajustarStock(Long id, int delta) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        int nuevoStock = p.getStock() + delta;
        if (nuevoStock < 0) {
            throw new BusinessException("Stock insuficiente para \"" + p.getTitulo() + "\". Disponible: " + p.getStock());
        }
        p.setStock(nuevoStock);
        return ProductoDTO.fromEntity(productoRepository.save(p));
    }
}
