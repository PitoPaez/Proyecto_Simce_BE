package OH.simce.proyecto.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import OH.simce.proyecto.Model.Ejercicio;
import OH.simce.proyecto.Repository.EjercicioRepository;

@Service
public class EjercicioService {

    private final EjercicioRepository ejercicioRepository;

    public EjercicioService(EjercicioRepository ejercicioRepository) {
        this.ejercicioRepository = ejercicioRepository;
    }

    @Transactional
    public Ejercicio guardar(Ejercicio ejercicio) {
        if (ejercicio.getOrden() == null) {
            Integer siguienteOrden = ejercicioRepository.obtenerUltimoOrden() + 1;
            ejercicio.setOrden(siguienteOrden);
        }
        return ejercicioRepository.save(ejercicio);
    }

    @Transactional
    public List<Ejercicio> guardarVarios(List<Ejercicio> ejercicios) {
        int ordenActual = ejercicioRepository.obtenerUltimoOrden();
        for (Ejercicio ej : ejercicios) {
            if (ej.getOrden() == null) {
                ordenActual++;
                ej.setOrden(ordenActual);
            }
        }
        return ejercicioRepository.saveAll(ejercicios);
    }

    @Transactional(readOnly = true)
    public List<Ejercicio> obtenerTodos() {
        return ejercicioRepository.findAllByOrderByOrdenAsc();
    }

    @Transactional(readOnly = true)
    public List<Ejercicio> obtenerPorEje(String eje) {
        return ejercicioRepository.findByEjeOrderByOrdenAsc(eje);
    }

    @Transactional(readOnly = true)
    public Ejercicio obtenerPorId(String id) {
        return ejercicioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el ejercicio con id: " + id));
    }

    @Transactional
    public Ejercicio actualizar(String id, Ejercicio datosActualizados) {
        Ejercicio existente = ejercicioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el ejercicio con id: " + id));

        existente.setEje(datosActualizados.getEje());
        existente.setTema(datosActualizados.getTema());
        existente.setTipo(datosActualizados.getTipo());
        existente.setContenido(datosActualizados.getContenido());

        if (datosActualizados.getOrden() != null) {
            existente.setOrden(datosActualizados.getOrden());
        }

        return ejercicioRepository.save(existente);
    }

    @Transactional
    public void eliminar(String id) {
        if (!ejercicioRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "No se encontró el ejercicio con id: " + id);
        }
        ejercicioRepository.deleteById(id);
    }
}