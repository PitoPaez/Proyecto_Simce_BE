package OH.simce.proyecto.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import OH.simce.proyecto.Model.Ejercicio;
import OH.simce.proyecto.Service.EjercicioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;


@RestController
@RequestMapping("/ejercicios")
@CrossOrigin(origins = "*")
@Tag(name = "1. Ejercicios SIMCE", description = "Operaciones CRUD para gestionar las preguntas de 4° básico")
public class EjercicioController {

    private final EjercicioService servicio;

    public EjercicioController(EjercicioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @Operation(summary = "Crear una nueva pregunta", description = "Guarda una pregunta individual con su contenido JSON (enunciado, visual, opciones, pistas y solución).")
    public ResponseEntity<Ejercicio> crear(@RequestBody Ejercicio ejercicio) {
        return new ResponseEntity<>(servicio.guardar(ejercicio), HttpStatus.CREATED);
    }

    @PostMapping("/lote_preguntas")
    @Operation(summary = "Cargar lote de preguntas", description = "Inserta múltiples preguntas en una sola petición.")
    public ResponseEntity<List<Ejercicio>> crearLote(@RequestBody List<Ejercicio> ejercicios) {
        return new ResponseEntity<>(servicio.guardarVarios(ejercicios), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Listar preguntas", description = "Obtiene todas las preguntas o filtra por eje temático (numeros, patrones, geometria, medicion, datos).")
    public ResponseEntity<List<Ejercicio>> listar(@RequestParam(required = false) String eje) {
        if (eje != null && !eje.isBlank()) {
            return ResponseEntity.ok(servicio.obtenerPorEje(eje));
        }
        return ResponseEntity.ok(servicio.obtenerTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pregunta por ID")
    public ResponseEntity<Ejercicio> obtenerPorId(@PathVariable String id) {
        return ResponseEntity.ok(servicio.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar pregunta existente")
    public ResponseEntity<Ejercicio> actualizar(
            @PathVariable String id,
            @RequestBody Ejercicio ejercicio) {
        return ResponseEntity.ok(servicio.actualizar(id, ejercicio));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pregunta")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}