package cl.duoc.taller.ordenes;

import cl.duoc.taller.seguridad.Usuario;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    List<Orden> findByEstadoNotOrderByFechaIngreso(EstadoOrden estado);

    List<Orden> findByMecanicoAndEstadoNotOrderByFechaIngreso(Usuario mecanico, EstadoOrden estado);

    List<Orden> findTop20ByEstadoOrderByFechaEntregaDesc(EstadoOrden estado);

    List<Orden> findByVehiculoIdOrderByFechaIngresoDesc(Long vehiculoId);

    boolean existsByVehiculoIdAndEstadoNot(Long vehiculoId, EstadoOrden estado);

    @Query("select o from Orden o where o.fechaIngreso >= :desde and o.fechaIngreso < :hasta order by o.fechaIngreso")
    List<Orden> ingresadasEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Orden o where o.id = :id")
    Optional<Orden> bloquear(@Param("id") Long id);
}
