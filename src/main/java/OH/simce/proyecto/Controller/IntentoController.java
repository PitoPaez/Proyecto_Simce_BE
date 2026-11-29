package OH.simce.proyecto.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import OH.simce.proyecto.DTO.EstadisticaPreguntaDTO;
import OH.simce.proyecto.Model.Intento;
import OH.simce.proyecto.Service.IntentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/intentos")
@CrossOrigin(origins = "*")
@Tag(name = "2. Intentos y Estadísticas", description = "Registro de respuestas de estudiantes y métricas para el panel docente")
public class IntentoController {

    private final IntentoService intentoService;

    public IntentoController(IntentoService intentoService) {
        this.intentoService = intentoService;
    }

    @PostMapping
    @Operation(summary = "Registrar intento de estudiante", description = "Guarda el resultado de una pregunta respondida (acierto a la primera, errores cometidos, pistas usadas).")
    public ResponseEntity<Intento> registrarIntento(@Valid @RequestBody Intento intento) {
        Intento guardado = intentoService.registrar(intento);
        return new ResponseEntity<>(guardado, HttpStatus.CREATED);
    }

    @GetMapping("/estadisticas")
    @Operation(summary = "Consultar estadísticas globales y por pregunta", description = "Calcula total de intentos, tasa de acierto a la primera y errores acumulados para el panel docente.")
    public ResponseEntity<List<EstadisticaPreguntaDTO>> obtenerEstadisticas() {
        return ResponseEntity.ok(intentoService.calcularEstadisticas());
    }
}