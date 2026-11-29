package OH.simce.proyecto.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import OH.simce.proyecto.Model.Ejercicio;

@Repository
public interface EjercicioRepository extends JpaRepository<Ejercicio, String> {

    // Spring arma la consulta SQL leyendo el nombre del método.
    List<Ejercicio> findAllByOrderByOrdenAsc();

    List<Ejercicio> findByEjeOrderByOrdenAsc(String eje);

    @Query("SELECT COALESCE(MAX(e.orden), 0) FROM Ejercicio e")
    Integer obtenerUltimoOrden();
    
}