package cl.duoc.taller.inventario;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByRepuestoIdOrderByFechaDesc(Long repuestoId);

    List<MovimientoInventario> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
