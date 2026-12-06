package pe.idat.biblioteca.service;

import pe.idat.biblioteca.domain.Libro;
import pe.idat.biblioteca.dto.LibroRequest;
import pe.idat.biblioteca.dto.LibroResponse;
import pe.idat.biblioteca.exception.BadRequestException;
import pe.idat.biblioteca.exception.ConflictException;
import pe.idat.biblioteca.exception.ResourceNotFoundException;
import pe.idat.biblioteca.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class LibroService {
    private final LibroRepository repository;

    public LibroService(LibroRepository repository) {
        this.repository = repository;
    }

    public List<LibroResponse> listar(String buscar) {
        List<Libro> libros = buscar == null || buscar.isBlank()
                ? repository.findAll()
                : repository.buscarPorTituloOAutor(buscar.trim());
        return libros.stream().map(this::toResponse).toList();
    }

    public LibroResponse obtener(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado")));
    }

    @Transactional
    public LibroResponse crear(LibroRequest request) {
        if (repository.findByIsbn(request.isbn()).isPresent()) {
            throw new ConflictException("Ya existe un libro con ese ISBN");
        }
        Libro libro = new Libro();
        libro.setTitulo(request.titulo().trim());
        libro.setAutor(request.autor().trim());
        libro.setIsbn(request.isbn().trim());
        libro.setStock(request.stock());
        return toResponse(repository.save(libro));
    }

    @Transactional
    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        repository.findByIsbn(request.isbn())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> { throw new ConflictException("Ya existe un libro con ese ISBN"); });
        libro.setTitulo(request.titulo().trim());
        libro.setAutor(request.autor().trim());
        libro.setIsbn(request.isbn().trim());
        libro.setStock(request.stock());
        return toResponse(repository.save(libro));
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
        if (!libro.getPrestamos().isEmpty()) {
            throw new BadRequestException("No se puede eliminar un libro con préstamos asociados");
        }
        repository.delete(libro);
    }

    public Libro findEntityById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado"));
    }

    private LibroResponse toResponse(Libro libro) {
        return new LibroResponse(libro.getId(), libro.getTitulo(), libro.getAutor(), libro.getIsbn(), libro.getStock());
    }
}
