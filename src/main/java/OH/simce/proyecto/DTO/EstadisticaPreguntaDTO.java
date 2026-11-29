package OH.simce.proyecto.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadisticaPreguntaDTO {
    private String ejercicioId;
    private String eje;
    private String enunciado;
    private long totalIntentos;
    private long aciertosPrimerIntento;
    private long totalErrores;
    private long vecesMostroSolucion;
    private double tasaAciertoPrimera; // Porcentaje 0.0 a 100.0
}