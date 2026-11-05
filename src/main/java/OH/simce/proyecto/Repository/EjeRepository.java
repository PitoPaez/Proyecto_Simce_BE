package OH.simce.proyecto.Repository;

import OH.simce.proyecto.Model.Eje;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EjeRepository extends JpaRepository<Eje, String> {
}