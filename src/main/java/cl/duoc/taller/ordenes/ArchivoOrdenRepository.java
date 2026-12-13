package cl.duoc.taller.ordenes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArchivoOrdenRepository extends JpaRepository<ArchivoOrden, Long> {

    List<ArchivoOrden> findByOrdenIdOrderByFechaAsc(Long ordenId);

    List<ArchivoOrden> findByOrdenIdAndPublicadoTrueOrderByFechaPublicacionAsc(Long ordenId);
}
