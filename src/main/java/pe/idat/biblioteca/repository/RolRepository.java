package pe.idat.biblioteca.repository;

import pe.idat.biblioteca.domain.Rol;
import pe.idat.biblioteca.domain.RolNombre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(RolNombre nombre);
}
