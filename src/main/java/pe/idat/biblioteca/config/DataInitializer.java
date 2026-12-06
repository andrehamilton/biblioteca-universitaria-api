package pe.idat.biblioteca.config;

import pe.idat.biblioteca.domain.Rol;
import pe.idat.biblioteca.domain.RolNombre;
import pe.idat.biblioteca.domain.Usuario;
import pe.idat.biblioteca.repository.RolRepository;
import pe.idat.biblioteca.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Set;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner inicializarDatos(RolRepository rolRepository,
                                       UsuarioRepository usuarioRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${app.admin.email}") String adminEmail,
                                       @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            Rol adminRole = rolRepository.findByNombre(RolNombre.ADMIN)
                    .orElseGet(() -> rolRepository.save(new Rol(RolNombre.ADMIN)));
            rolRepository.findByNombre(RolNombre.USER)
                    .orElseGet(() -> rolRepository.save(new Rol(RolNombre.USER)));

            if (usuarioRepository.findByEmail(adminEmail.toLowerCase()).isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombre("Administrador");
                admin.setEmail(adminEmail.toLowerCase());
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRoles(Set.of(adminRole));
                usuarioRepository.save(admin);
            }
        };
    }
}
