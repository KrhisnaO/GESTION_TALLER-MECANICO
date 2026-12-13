package cl.duoc.taller.repository;

import cl.duoc.taller.entity.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByRepuestoIdOrderByFechaDesc(Long repuestoId);

    List<MovimientoInventario> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
