package cl.duoc.taller.repository;

import cl.duoc.taller.entity.NotaOrden;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotaOrdenRepository extends JpaRepository<NotaOrden, Long> {

    List<NotaOrden> findByOrdenIdOrderByFechaAsc(Long ordenId);

    List<NotaOrden> findByOrdenIdAndPublicadaTrueOrderByFechaPublicacionAsc(Long ordenId);
}
