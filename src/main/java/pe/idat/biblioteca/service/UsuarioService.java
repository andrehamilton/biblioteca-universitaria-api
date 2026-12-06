package pe.idat.biblioteca.service;

import pe.idat.biblioteca.domain.RolNombre;
import pe.idat.biblioteca.domain.Usuario;
import pe.idat.biblioteca.dto.UsuarioResponse;
import pe.idat.biblioteca.exception.BadRequestException;
import pe.idat.biblioteca.exception.ResourceNotFoundException;
import pe.idat.biblioteca.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UsuarioService {
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado")));
    }

    @Transactional
    public UsuarioResponse desactivar(Long id) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        usuario.setActivo(false);
        return toResponse(repository.save(usuario));
    }

    public Usuario findEntityById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        var roles = usuario.getRoles().stream()
                .map(rol -> rol.getNombre().name())
                .collect(Collectors.toSet());
        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getEmail(), usuario.isActivo(), roles);
    }
}
