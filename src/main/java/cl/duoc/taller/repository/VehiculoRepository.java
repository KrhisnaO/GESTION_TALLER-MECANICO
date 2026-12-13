package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Vehiculo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    Optional<Vehiculo> findByPatente(String patente);

    List<Vehiculo> findByActivoTrueOrderByPatente();
}
