package pe.idat.biblioteca.repository;

import pe.idat.biblioteca.domain.EstadoPrestamo;
import pe.idat.biblioteca.domain.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    List<Prestamo> findByUsuarioIdOrderByFechaPrestamoDesc(Long usuarioId);
    List<Prestamo> findByUsuarioIdAndEstadoOrderByFechaPrestamoDesc(Long usuarioId, EstadoPrestamo estado);
    boolean existsByUsuarioIdAndLibroIdAndEstado(Long usuarioId, Long libroId, EstadoPrestamo estado);
}
