package pe.idat.biblioteca.controller;

import pe.idat.biblioteca.dto.PrestamoRequest;
import pe.idat.biblioteca.dto.PrestamoResponse;
import pe.idat.biblioteca.exception.ResourceNotFoundException;
import pe.idat.biblioteca.repository.UsuarioRepository;
import pe.idat.biblioteca.service.PrestamoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService prestamoService;
    private final UsuarioRepository usuarioRepository;

    public PrestamoController(PrestamoService prestamoService, UsuarioRepository usuarioRepository) {
        this.prestamoService = prestamoService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public PrestamoResponse registrar(@Valid @RequestBody PrestamoRequest request) {
        return prestamoService.registrar(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<PrestamoResponse> listar() {
        return prestamoService.listar();
    }

    @GetMapping("/mios")
    public List<PrestamoResponse> miHistorial(Authentication authentication) {
        var usuario = usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return prestamoService.historialUsuario(usuario.getId());
    }

    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<PrestamoResponse> historialUsuario(@PathVariable Long usuarioId) {
        return prestamoService.historialUsuario(usuarioId);
    }

    @PutMapping("/{id}/devolver")
    @PreAuthorize("hasRole('ADMIN')")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }
}
