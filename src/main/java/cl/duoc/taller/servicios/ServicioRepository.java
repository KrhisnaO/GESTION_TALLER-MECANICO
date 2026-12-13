package cl.duoc.taller.servicios;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    Optional<Servicio> findByNombreIgnoreCase(String nombre);

    List<Servicio> findAllByOrderByNombre();

    List<Servicio> findByActivoTrueOrderByNombre();

    List<Servicio> findByNombreContainingIgnoreCaseOrderByNombre(String nombre);
}
