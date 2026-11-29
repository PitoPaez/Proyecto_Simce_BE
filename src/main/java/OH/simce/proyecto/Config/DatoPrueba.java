package OH.simce.proyecto.Config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import OH.simce.proyecto.Model.Rol;
import OH.simce.proyecto.Model.Usuario;
import OH.simce.proyecto.Repository.UsuarioRepository;

@Component
public class DatoPrueba implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DatoPrueba(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername("docente")) {
            Usuario docente = new Usuario();
            docente.setUsername("docente");
            docente.setPassword(passwordEncoder.encode("docente123"));
            docente.setNombreCompleto("Profesor(a) 4° Básico");
            docente.setRol(Rol.ROLE_DOCENTE);
            usuarioRepository.save(docente);
        }

        if (!usuarioRepository.existsByUsername("estudiante")) {
            Usuario estudiante = new Usuario();
            estudiante.setUsername("estudiante");
            estudiante.setPassword(passwordEncoder.encode("estudiante123"));
            estudiante.setNombreCompleto("Estudiante 4° Básico");
            estudiante.setRol(Rol.ROLE_ESTUDIANTE);
            usuarioRepository.save(estudiante);
        }
    }
}