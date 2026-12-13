package cl.duoc.taller.repository;

import cl.duoc.taller.entity.HistorialEstado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {

    List<HistorialEstado> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
