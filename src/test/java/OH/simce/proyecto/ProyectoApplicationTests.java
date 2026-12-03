package OH.simce.proyecto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import OH.simce.proyecto.Controller.AuthController;
import OH.simce.proyecto.Controller.EjercicioController;
import OH.simce.proyecto.DTO.EstadisticaPreguntaDTO;
import OH.simce.proyecto.Model.Ejercicio;
import OH.simce.proyecto.Model.Intento;
import OH.simce.proyecto.Model.Rol;
import OH.simce.proyecto.Model.Usuario;
import OH.simce.proyecto.Repository.EjercicioRepository;
import OH.simce.proyecto.Repository.IntentoRepository;
import OH.simce.proyecto.Repository.UsuarioRepository;
import OH.simce.proyecto.Security.JwtService;
import OH.simce.proyecto.Service.EjercicioService;
import OH.simce.proyecto.Service.IntentoService;
import io.jsonwebtoken.ExpiredJwtException;

@ExtendWith(MockitoExtension.class)
class ProyectoApplicationTests {

    private static final String JWT_SECRET_TEST =
            "ClaveSecretaDePruebaParaOHSimce2026ConMasDe32Bytes";

    @Mock
    private EjercicioRepository ejercicioRepository;

    @Mock
    private IntentoRepository intentoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private AuthenticationManager authenticationManager;

    private JwtService jwtService;
    private EjercicioService ejercicioService;
    private IntentoService intentoService;
    private EjercicioController ejercicioController;
    private AuthController authController;

    private Usuario docente;
    private Usuario estudiante;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", JWT_SECRET_TEST);
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3_600_000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpirationMs", 86_400_000L);

        ejercicioService = new EjercicioService(ejercicioRepository);
        intentoService = new IntentoService(intentoRepository, ejercicioRepository);
        ejercicioController = new EjercicioController(ejercicioService);
        authController = new AuthController(authenticationManager, usuarioRepository, jwtService);

        docente = new Usuario(1L, "docente", "hash-docente", "Profesor(a) 4° Básico", Rol.ROLE_DOCENTE);
        estudiante = new Usuario(2L, "estudiante", "hash-estudiante", "Estudiante 4° Básico", Rol.ROLE_ESTUDIANTE);
    }

    // ==================== 1. SEGURIDAD JWT Y ROLES ====================

    @Test
    @DisplayName("JWT: genera un access token válido y reconoce al usuario correcto")
    void generarYValidarTokenJwt() {
        String token = jwtService.generarToken(docente);

        assertNotNull(token);
        assertEquals("docente", jwtService.extraerUsername(token));
        assertTrue(jwtService.esTokenValido(token, docente));
        assertFalse(jwtService.esTokenValido(token, estudiante));
    }

    @Test
    @DisplayName("JWT: genera un refresh token vigente para renovar sesión")
    void generarYValidarRefreshToken() {
        String refreshToken = jwtService.generarRefreshToken(docente);

        assertNotNull(refreshToken);
        assertEquals("docente", jwtService.extraerUsername(refreshToken));
        assertFalse(jwtService.estaExpirado(refreshToken));
        assertTrue(jwtService.esTokenValido(refreshToken, docente));
    }

    @Test
    @DisplayName("JWT: rechaza un token expirado lanzando ExpiredJwtException")
    void rechazarTokenExpirado() {
        JwtService jwtExpirado = new JwtService();
        ReflectionTestUtils.setField(jwtExpirado, "secretKey", JWT_SECRET_TEST);
        ReflectionTestUtils.setField(jwtExpirado, "jwtExpirationMs", -1_000L);
        ReflectionTestUtils.setField(jwtExpirado, "refreshExpirationMs", -1_000L);

        String tokenVencido = jwtExpirado.generarToken(docente);

        assertThrows(ExpiredJwtException.class, () -> jwtExpirado.esTokenValido(tokenVencido, docente));
    }

    @Test
    @DisplayName("Roles: Usuario expone correctamente su autoridad para Spring Security")
    void usuarioExponeRolSpringSecurity() {
        assertEquals("ROLE_DOCENTE", docente.getAuthorities().iterator().next().getAuthority());
        assertEquals("ROLE_ESTUDIANTE", estudiante.getAuthorities().iterator().next().getAuthority());
    }

    // ==================== 2. AUTENTICACIÓN (/auth) ====================

    @Test
    @DisplayName("Auth: login exitoso devuelve 200 OK con token, refreshToken y rol")
    @SuppressWarnings("unchecked")
    void loginExitosoRetornaTokensYRol() {
        when(usuarioRepository.findByUsername("docente")).thenReturn(Optional.of(docente));

        ResponseEntity<?> respuesta = authController.login(Map.of(
                "username", "docente",
                "password", "docente123"
        ));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) respuesta.getBody();
        assertNotNull(body);
        assertNotNull(body.get("token"));
        assertNotNull(body.get("refreshToken"));
        assertEquals("docente", body.get("username"));
        assertEquals("ROLE_DOCENTE", body.get("rol"));
    }

    @Test
    @DisplayName("Auth: login con credenciales incorrectas devuelve 401 Unauthorized")
    void loginInvalidoRetorna401() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        ResponseEntity<?> respuesta = authController.login(Map.of(
                "username", "docente",
                "password", "clave-erronea"
        ));

        assertEquals(HttpStatus.UNAUTHORIZED, respuesta.getStatusCode());
    }

    @Test
    @DisplayName("Auth: refresh con refreshToken válido emite un nuevo access token")
    @SuppressWarnings("unchecked")
    void refreshTokenValidoRenuevaAcceso() {
        String refreshToken = jwtService.generarRefreshToken(docente);
        when(usuarioRepository.findByUsername("docente")).thenReturn(Optional.of(docente));

        ResponseEntity<?> respuesta = authController.refresh(Map.of("refreshToken", refreshToken));

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        Map<String, Object> body = (Map<String, Object>) respuesta.getBody();
        assertNotNull(body);
        assertNotNull(body.get("token"));
        assertEquals("ROLE_DOCENTE", body.get("rol"));
    }

    // ==================== 3. CRUD DE EJERCICIOS (/ejercicios) ====================

    @Test
    @DisplayName("CRUD Create: guardar ejercicio sin orden asigna el siguiente orden correlativo")
    void crearEjercicioAsignaOrdenAutomatico() {
        Ejercicio nuevo = crearEjercicioEjemplo("num-test", "numeros", null, "¿Cuánto es 125 + 75?");
        when(ejercicioRepository.obtenerUltimoOrden()).thenReturn(10);
        when(ejercicioRepository.save(any(Ejercicio.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<Ejercicio> respuesta = ejercicioController.crear(nuevo);

        assertEquals(HttpStatus.CREATED, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(11, respuesta.getBody().getOrden());
        verify(ejercicioRepository).save(nuevo);
    }

    @Test
    @DisplayName("CRUD Read: listar por eje temático filtra correctamente los ejercicios")
    void listarEjerciciosPorEje() {
        Ejercicio ej = crearEjercicioEjemplo("geo-1", "geometria", 1, "¿Cuántas caras tiene un cubo?");
        when(ejercicioRepository.findByEjeOrderByOrdenAsc("geometria")).thenReturn(List.of(ej));

        ResponseEntity<List<Ejercicio>> respuesta = ejercicioController.listar("geometria");

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(1, respuesta.getBody().size());
        assertEquals("geometria", respuesta.getBody().get(0).getEje());
    }

    @Test
    @DisplayName("CRUD Update: actualizar ejercicio existente persiste los nuevos datos")
    void actualizarEjercicioExistente() {
        Ejercicio original = crearEjercicioEjemplo("num-1", "numeros", 1, "Enunciado original");
        Ejercicio actualizado = crearEjercicioEjemplo("num-1", "numeros", 2, "Enunciado actualizado");

        when(ejercicioRepository.findById("num-1")).thenReturn(Optional.of(original));
        when(ejercicioRepository.save(any(Ejercicio.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<Ejercicio> respuesta = ejercicioController.actualizar("num-1", actualizado);

        assertEquals(HttpStatus.OK, respuesta.getStatusCode());
        assertNotNull(respuesta.getBody());
        assertEquals(2, respuesta.getBody().getOrden());
        assertEquals("Enunciado actualizado", respuesta.getBody().getContenido().get("enunciado"));
    }

    @Test
    @DisplayName("CRUD Delete: elimina ejercicio existente (204) y lanza 404 si no existe")
    void eliminarEjercicioExistenteYNoExistente() {
        when(ejercicioRepository.existsById("num-1")).thenReturn(true);
        ResponseEntity<Void> respuestaOk = ejercicioController.eliminar("num-1");

        assertEquals(HttpStatus.NO_CONTENT, respuestaOk.getStatusCode());
        verify(ejercicioRepository).deleteById("num-1");

        when(ejercicioRepository.existsById("inexistente")).thenReturn(false);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> ejercicioService.eliminar("inexistente")
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    // ==================== 4. INTENTOS Y ESTADÍSTICAS (/intentos) ====================

    @Test
    @DisplayName("Intentos: prePersist inicializa fecha y contadores por defecto al registrar")
    void registrarIntentoInicializaValoresPorDefecto() {
        Intento intento = new Intento();
        intento.setEjercicioId("num-1");
        intento.setPrimerIntento(true);
        intento.setErroresCometidos(null);
        intento.setPistasUsadas(null);
        intento.setMostroSolucion(null);

        intento.prePersist();
        when(intentoRepository.save(intento)).thenReturn(intento);

        Intento guardado = intentoService.registrar(intento);

        assertNotNull(guardado.getFechaRegistro());
        assertEquals(0, guardado.getErroresCometidos());
        assertEquals(0, guardado.getPistasUsadas());
        assertFalse(guardado.getMostroSolucion());
    }

    @Test
    @DisplayName("Estadísticas: calcula correctamente la tasa de acierto al primer intento")
    void calcularEstadisticasPorPregunta() {
        Ejercicio ejConDatos = crearEjercicioEjemplo("num-1", "numeros", 1, "¿Cuánto es 324 - 158?");
        Ejercicio ejSinDatos = crearEjercicioEjemplo("pat-1", "patrones", 2, "¿Qué número sigue en la secuencia?");

        List<Object[]> resumen = new ArrayList<>();
        resumen.add(new Object[] { "num-1", 4L, 3L, 2L, 1L });

        when(intentoRepository.obtenerResumenPorEjercicio()).thenReturn(resumen);
        when(ejercicioRepository.findAll()).thenReturn(List.of(ejConDatos, ejSinDatos));

        List<EstadisticaPreguntaDTO> stats = intentoService.calcularEstadisticas();

        assertEquals(2, stats.size());

        EstadisticaPreguntaDTO s1 = stats.get(0);
        assertEquals("num-1", s1.getEjercicioId());
        assertEquals(4L, s1.getTotalIntentos());
        assertEquals(3L, s1.getAciertosPrimerIntento());
        assertEquals(2L, s1.getTotalErrores());
        assertEquals(1L, s1.getVecesMostroSolucion());
        assertEquals(75.0, s1.getTasaAciertoPrimera());

        EstadisticaPreguntaDTO s2 = stats.get(1);
        assertEquals("pat-1", s2.getEjercicioId());
        assertEquals(0L, s2.getTotalIntentos());
        assertEquals(0.0, s2.getTasaAciertoPrimera());
    }

    private Ejercicio crearEjercicioEjemplo(String id, String eje, Integer orden, String enunciado) {
        Ejercicio ej = new Ejercicio();
        ej.setId(id);
        ej.setEje(eje);
        ej.setTema("tema-prueba");
        ej.setTipo("alternativas");
        ej.setOrden(orden);
        ej.setContenido(Map.of(
                "enunciado", enunciado,
                "opciones", List.of(),
                "pistas", List.of("Revisa los datos"),
                "solucion", "Solución paso a paso"
        ));
        return ej;
    }
}
