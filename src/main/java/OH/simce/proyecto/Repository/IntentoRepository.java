package OH.simce.proyecto.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import OH.simce.proyecto.Model.Intento;

@Repository
public interface IntentoRepository extends JpaRepository<Intento, Long> {

    @Query("""
        SELECT i.ejercicioId,
               COUNT(i),
               SUM(CASE WHEN i.primerIntento = true THEN 1 ELSE 0 END),
               COALESCE(SUM(i.erroresCometidos), 0),
               SUM(CASE WHEN i.mostroSolucion = true THEN 1 ELSE 0 END)
        FROM Intento i
        GROUP BY i.ejercicioId
    """)
    List<Object[]> obtenerResumenPorEjercicio();

    void deleteByEjercicioId(String ejercicioId);
}