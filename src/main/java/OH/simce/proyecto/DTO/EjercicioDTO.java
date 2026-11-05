package OH.simce.proyecto.DTO;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class EjercicioDTO {

    private String id;

    @JsonProperty("eje")
    private String ejeId; // Mapea el string 'numeros', 'patrones', etc.

    private String enunciado;

    private Map<String, Object> visual;

    private List<OpcionDTO> opciones;

    private List<String> pistas;

    private String solucion;

}