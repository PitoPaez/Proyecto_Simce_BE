package OH.simce.proyecto.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import OH.simce.proyecto.Model.Ejercicio;

@Repository
public interface EjercicioRepository extends JpaRepository<Ejercicio, String> {
    List<Ejercicio> findByEjeId(String ejeId);
}