package OH.simce.proyecto.Controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import OH.simce.proyecto.Model.Usuario;
import OH.simce.proyecto.Repository.UsuarioRepository;
import OH.simce.proyecto.Security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@Tag(name = "0. Autenticación JWT", description = "Inicio de sesión y renovación de tokens por rol")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    
    public AuthController(
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener tokens JWT")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String username = credenciales.get("username");
        String password = credenciales.get("password");

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password)
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario o contraseña incorrectos"));
        }

        Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
        String token = jwtService.generarToken(usuario);
        String refreshToken = jwtService.generarRefreshToken(usuario);

        return ResponseEntity.ok(Map.of(
                "token", token,
                "refreshToken", refreshToken,
                "username", usuario.getUsername(),
                "nombre", usuario.getNombreCompleto(),
                "rol", usuario.getRol().name()
        ));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar token de acceso usando refreshToken")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String refreshToken = body.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Falta refreshToken"));
        }

        try {
            String username = jwtService.extraerUsername(refreshToken);
            Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();

            if (!jwtService.esTokenValido(refreshToken, usuario)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Refresh token expirado o inválido"));
            }

            String nuevoToken = jwtService.generarToken(usuario);
            return ResponseEntity.ok(Map.of(
                    "token", nuevoToken,
                    "username", usuario.getUsername(),
                    "nombre", usuario.getNombreCompleto(),
                    "rol", usuario.getRol().name()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token inválido"));
        }
    }
}