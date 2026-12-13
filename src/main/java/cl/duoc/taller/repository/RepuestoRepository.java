package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Repuesto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {

    Optional<Repuesto> findByCodigoIgnoreCase(String codigo);

    List<Repuesto> findAllByOrderByNombre();

    List<Repuesto> findByActivoTrueOrderByNombre();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Repuesto r set r.stock = r.stock - :cantidad where r.id = :id and r.stock >= :cantidad")
    int descontar(@Param("id") Long id, @Param("cantidad") int cantidad);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Repuesto r set r.stock = r.stock + :cantidad where r.id = :id")
    int sumar(@Param("id") Long id, @Param("cantidad") int cantidad);
}
