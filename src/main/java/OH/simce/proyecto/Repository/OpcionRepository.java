package OH.simce.proyecto.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import OH.simce.proyecto.Model.Opcion;

@Repository
public interface OpcionRepository extends JpaRepository<Opcion, Long> {
}