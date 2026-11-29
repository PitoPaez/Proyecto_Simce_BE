package OH.simce.proyecto.Model;

import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ejercicios")
@Data
@NoArgsConstructor
public class Ejercicio {

    @Id
    private String id;      // ejemplo: "vp-alicia"

    @NotBlank 
    private String eje;     // ejemplo: "numeros"

    @NotBlank
    private String tema;    // ejemplo: "valor-posicional"

    @NotBlank
    private String tipo;    // ejemplo: "alternativas"

    @NotNull 
    private Integer orden;  // para devolverlos en el mismo orden en que llegaron

    // La pregunta completa, tal como la usa React, guardada como JSON.
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "longtext", nullable = false)
    private Map<String, Object> contenido;
}