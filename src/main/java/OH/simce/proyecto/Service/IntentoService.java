package OH.simce.proyecto.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import OH.simce.proyecto.DTO.EstadisticaPreguntaDTO;
import OH.simce.proyecto.Model.Ejercicio;
import OH.simce.proyecto.Model.Intento;
import OH.simce.proyecto.Repository.EjercicioRepository;
import OH.simce.proyecto.Repository.IntentoRepository;

@Service
public class IntentoService {

    private final IntentoRepository intentoRepository;
    private final EjercicioRepository ejercicioRepository;

    public IntentoService(IntentoRepository intentoRepository, EjercicioRepository ejercicioRepository) {
        this.intentoRepository = intentoRepository;
        this.ejercicioRepository = ejercicioRepository;
    }

    public Intento registrar(Intento intento) {
        return intentoRepository.save(intento);
    }

    public List<EstadisticaPreguntaDTO> calcularEstadisticas() {
        List<Object[]> filas = intentoRepository.obtenerResumenPorEjercicio();
        Map<String, Object[]> mapaMetricas = new HashMap<>();

        for (Object[] fila : filas) {
            String ejercicioId = (String) fila[0];
            mapaMetricas.put(ejercicioId, fila);
        }

        List<Ejercicio> ejercicios = ejercicioRepository.findAll();
        List<EstadisticaPreguntaDTO> resultado = new ArrayList<>();

        for (Ejercicio ej : ejercicios) {
            Object[] metrica = mapaMetricas.get(ej.getId());

            long total = metrica != null ? ((Number) metrica[1]).longValue() : 0L;
            long aciertosPrimera = metrica != null ? ((Number) metrica[2]).longValue() : 0L;
            long errores = metrica != null ? ((Number) metrica[3]).longValue() : 0L;
            long vioSolucion = metrica != null ? ((Number) metrica[4]).longValue() : 0L;

            double tasa = total > 0
                    ? Math.round((aciertosPrimera * 1000.0) / total) / 10.0
                    : 0.0;

            String enunciado = "";
            if (ej.getContenido() != null && ej.getContenido().get("enunciado") != null) {
                enunciado = ej.getContenido().get("enunciado").toString();
            }

            resultado.add(new EstadisticaPreguntaDTO(
                    ej.getId(),
                    ej.getEje(),
                    enunciado,
                    total,
                    aciertosPrimera,
                    errores,
                    vioSolucion,
                    tasa
            ));
        }

        return resultado;
    }
}