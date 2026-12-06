package pe.idat.biblioteca.service;

import pe.idat.biblioteca.domain.*;
import pe.idat.biblioteca.dto.PrestamoRequest;
import pe.idat.biblioteca.dto.PrestamoResponse;
import pe.idat.biblioteca.exception.BadRequestException;
import pe.idat.biblioteca.exception.ResourceNotFoundException;
import pe.idat.biblioteca.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrestamoService {
    private final PrestamoRepository prestamoRepository;
    private final UsuarioService usuarioService;
    private final LibroService libroService;

    public PrestamoService(PrestamoRepository prestamoRepository, UsuarioService usuarioService, LibroService libroService) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioService = usuarioService;
        this.libroService = libroService;
    }

    @Transactional
    public PrestamoResponse registrar(PrestamoRequest request) {
        Usuario usuario = usuarioService.findEntityById(request.usuarioId());
        if (!usuario.isActivo()) throw new BadRequestException("El usuario está inactivo");

        Libro libro = libroService.findEntityById(request.libroId());
        if (libro.getStock() <= 0) throw new BadRequestException("No hay unidades disponibles");
        if (prestamoRepository.existsByUsuarioIdAndLibroIdAndEstado(
                usuario.getId(), libro.getId(), EstadoPrestamo.PRESTADO)) {
            throw new BadRequestException("El usuario ya tiene este libro prestado");
        }

        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaDevolucionEsperada(request.fechaDevolucionEsperada());
        libro.setStock(libro.getStock() - 1);
        return toResponse(prestamoRepository.save(prestamo));
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> historialUsuario(Long usuarioId) {
        return prestamoRepository.findByUsuarioIdOrderByFechaPrestamoDesc(usuarioId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<PrestamoResponse> listar() {
        return prestamoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public PrestamoResponse devolver(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado"));
        if (prestamo.getEstado() == EstadoPrestamo.DEVUELTO) {
            throw new BadRequestException("El préstamo ya fue devuelto");
        }
        prestamo.setEstado(EstadoPrestamo.DEVUELTO);
        prestamo.setFechaDevolucionReal(LocalDateTime.now());
        Libro libro = prestamo.getLibro();
        libro.setStock(libro.getStock() + 1);
        return toResponse(prestamoRepository.save(prestamo));
    }

    private PrestamoResponse toResponse(Prestamo prestamo) {
        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getUsuario().getId(),
                prestamo.getUsuario().getNombre(),
                prestamo.getLibro().getId(),
                prestamo.getLibro().getTitulo(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucionEsperada(),
                prestamo.getFechaDevolucionReal(),
                prestamo.getEstado().name()
        );
    }
}
