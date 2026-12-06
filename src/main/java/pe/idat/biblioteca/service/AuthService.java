package pe.idat.biblioteca.service;

import pe.idat.biblioteca.domain.Rol;
import pe.idat.biblioteca.domain.RolNombre;
import pe.idat.biblioteca.domain.Usuario;
import pe.idat.biblioteca.dto.auth.*;
import pe.idat.biblioteca.exception.ConflictException;
import pe.idat.biblioteca.repository.RolRepository;
import pe.idat.biblioteca.repository.UsuarioRepository;
import pe.idat.biblioteca.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import pe.idat.biblioteca.security.CustomUserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                       PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.email().toLowerCase())) {
            throw new ConflictException("El correo ya está registrado");
        }
        Rol rolUsuario = rolRepository.findByNombre(RolNombre.USER)
                .orElseThrow(() -> new IllegalStateException("Rol USER no inicializado"));
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre().trim());
        usuario.setEmail(request.email().trim().toLowerCase());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRoles(Set.of(rolUsuario));
        usuarioRepository.save(usuario);
        return login(new LoginRequest(usuario.getEmail(), request.password()));
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        UserDetails details = userDetailsService.loadUserByUsername(request.email().trim().toLowerCase());
        Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow();
        Set<String> roles = details.getAuthorities().stream()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toSet());
        return new AuthResponse(jwtService.generateToken(details), "Bearer",
                usuario.getId(), usuario.getNombre(), usuario.getEmail(), roles);
    }
}
