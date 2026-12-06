package pe.idat.biblioteca.repository;

import pe.idat.biblioteca.domain.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    Optional<Libro> findByIsbn(String isbn);

    @Query("SELECT l FROM Libro l WHERE lower(l.titulo) LIKE lower(concat('%', :texto, '%')) OR lower(l.autor) LIKE lower(concat('%', :texto, '%'))")
    List<Libro> buscarPorTituloOAutor(@Param("texto") String texto);
}
