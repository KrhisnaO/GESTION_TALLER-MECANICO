package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.enums.EstadoPresupuesto;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {

    List<Presupuesto> findByOrdenIdOrderByNumeroVersionDesc(Long ordenId);

    Optional<Presupuesto> findFirstByOrdenIdAndEstadoOrderByNumeroVersionDesc(Long ordenId, EstadoPresupuesto estado);

    Optional<Presupuesto> findFirstByOrdenIdOrderByNumeroVersionDesc(Long ordenId);

    List<Presupuesto> findByOrdenIdAndEstado(Long ordenId, EstadoPresupuesto estado);

    List<Presupuesto> findByOrdenIdAndEstadoInOrderByNumeroVersionDesc(Long ordenId, Collection<EstadoPresupuesto> estados);

    List<Presupuesto> findByOrdenIdInAndEstado(Collection<Long> ordenIds, EstadoPresupuesto estado);

    boolean existsByOrdenIdAndEstado(Long ordenId, EstadoPresupuesto estado);

    @Query("select coalesce(max(p.numeroVersion), 0) from Presupuesto p where p.orden.id = :ordenId")
    int maximaVersion(@Param("ordenId") Long ordenId);
}
