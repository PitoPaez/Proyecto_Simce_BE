package OH.simce.proyecto.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import OH.simce.proyecto.Repository.*;

import OH.simce.proyecto.DTO.EjercicioDTO;
import OH.simce.proyecto.DTO.OpcionDTO;
import OH.simce.proyecto.Model.Eje;
import OH.simce.proyecto.Model.Ejercicio;
import OH.simce.proyecto.Model.Opcion;

@Service
public class EjercicioService {

    private final EjercicioRepository ejercicioRepository;
    private final EjeRepository ejeRepository;

    public EjercicioService(EjercicioRepository ejercicioRepository, EjeRepository ejeRepository) {
        this.ejercicioRepository = ejercicioRepository;
        this.ejeRepository = ejeRepository;
    }

    @Transactional
    public EjercicioDTO guardar(EjercicioDTO dto) {
        Eje eje = ejeRepository.findById(dto.getEjeId())
                .orElseThrow(() -> new IllegalArgumentException("El Eje con id '" + dto.getEjeId() + "' no existe."));

        Ejercicio ejercicio = new Ejercicio();
        ejercicio.setId(dto.getId());
        ejercicio.setEje(eje);
        ejercicio.setEnunciado(dto.getEnunciado());
        ejercicio.setVisual(dto.getVisual());
        ejercicio.setPistas(dto.getPistas());
        ejercicio.setSolucion(dto.getSolucion());

        if (dto.getOpciones() != null) {
            ejercicio.setOpciones(
                dto.getOpciones().stream().map(o -> {
                    Opcion opcion = new Opcion();
                    opcion.setTexto(o.getTexto());
                    opcion.setCorrecta(Boolean.TRUE.equals(o.getCorrecta()));
                    opcion.setFeedback(o.getFeedback());
                    return opcion;
                }).collect(Collectors.toList())
            );
        }

        ejercicioRepository.save(ejercicio);
        return dto;
    }

    @Transactional(readOnly = true)
    public List<EjercicioDTO> obtenerTodos() {
        return ejercicioRepository.findAll().stream().map(ejercicio -> {
            EjercicioDTO dto = new EjercicioDTO();
            dto.setId(ejercicio.getId());
            dto.setEjeId(ejercicio.getEje().getId());
            dto.setEnunciado(ejercicio.getEnunciado());
            dto.setVisual(ejercicio.getVisual());
            dto.setPistas(ejercicio.getPistas());
            dto.setSolucion(ejercicio.getSolucion());
            
            if (ejercicio.getOpciones() != null) {
                dto.setOpciones(ejercicio.getOpciones().stream().map(op -> {
                    OpcionDTO opDto = new OpcionDTO();
                    opDto.setTexto(op.getTexto());
                    opDto.setCorrecta(op.getCorrecta());
                    opDto.setFeedback(op.getFeedback());
                    return opDto;
                }).collect(Collectors.toList()));
            }
            return dto;
        }).collect(Collectors.toList());
    }
}
