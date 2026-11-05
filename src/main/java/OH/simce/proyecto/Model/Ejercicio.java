package OH.simce.proyecto.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ejercicios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Ejercicio {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eje_id", nullable = false)
    private Eje eje;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String enunciado;

    // Esto leera json para cosas visuales
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> visual;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "ejercicio_id")
    @OrderColumn(name = "orden")
    private List<Opcion> opciones = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "ejercicio_pistas", joinColumns = @JoinColumn(name = "ejercicio_id"))
    @OrderColumn(name = "orden")
    @Column(name = "pista", columnDefinition = "TEXT")
    private List<String> pistas = new ArrayList<>();

    @Column(columnDefinition = "TEXT", nullable = false)
    private String solucion;

}