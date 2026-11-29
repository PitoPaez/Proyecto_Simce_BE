package OH.simce.proyecto.Model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "intentos")
@Data
@NoArgsConstructor
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "ejercicio_id", nullable = false)
    private String ejercicioId;

    @NotNull
    @Column(name = "primer_intento", nullable = false)
    private Boolean primerIntento;

    @Column(name = "errores_cometidos", nullable = false)
    private Integer erroresCometidos = 0;

    @Column(name = "pistas_usadas", nullable = false)
    private Integer pistasUsadas = 0;

    @Column(name = "mostro_solucion", nullable = false)
    private Boolean mostroSolucion = false;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void prePersist() {
        if (this.fechaRegistro == null) {
            this.fechaRegistro = LocalDateTime.now();
        }
        if (this.erroresCometidos == null) {
            this.erroresCometidos = 0;
        }
        if (this.pistasUsadas == null) {
            this.pistasUsadas = 0;
        }
        if (this.mostroSolucion == null) {
            this.mostroSolucion = false;
        }
    }
}