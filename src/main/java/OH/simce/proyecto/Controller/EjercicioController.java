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

import OH.simce.proyecto.DTO.EjercicioDTO;
import OH.simce.proyecto.Service.EjercicioService;

@RestController
@RequestMapping("/api/ejercicios")
@CrossOrigin(origins = "http://localhost:5173") 
public class EjercicioController {

    private final EjercicioService ejercicioService;

    public EjercicioController(EjercicioService ejercicioService) {
        this.ejercicioService = ejercicioService;
    }

    @PostMapping
    public ResponseEntity<EjercicioDTO> crearEjercicio(@RequestBody EjercicioDTO dto) {
        EjercicioDTO nuevoEjercicio = ejercicioService.guardar(dto);
        return new ResponseEntity<>(nuevoEjercicio, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<EjercicioDTO>> obtenerEjercicios() {
        List<EjercicioDTO> ejercicios = ejercicioService.obtenerTodos();
        return ResponseEntity.ok(ejercicios);
    }
}
