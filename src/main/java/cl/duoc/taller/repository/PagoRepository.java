package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Pago;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByOrdenIdOrderByFechaPagoAsc(Long ordenId);

    @Query("select sum(p.monto) from Pago p where p.orden.id = :ordenId and p.anulado = false")
    BigDecimal sumaValida(@Param("ordenId") Long ordenId);

    @Query("select sum(p.monto) from Pago p "
            + "where p.anulado = false and p.fechaPago >= :desde and p.fechaPago < :hasta")
    BigDecimal sumaValidaEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    default BigDecimal totalValido(Long ordenId) {
        BigDecimal suma = sumaValida(ordenId);
        return suma == null ? BigDecimal.ZERO : suma;
    }

    default BigDecimal totalValidoEntre(LocalDateTime desde, LocalDateTime hasta) {
        BigDecimal suma = sumaValidaEntre(desde, hasta);
        return suma == null ? BigDecimal.ZERO : suma;
    }

    @Query("select p.orden.id, sum(p.monto) from Pago p "
            + "where p.orden.id in :ordenIds and p.anulado = false group by p.orden.id")
    List<Object[]> sumasValidasPorOrden(@Param("ordenIds") Collection<Long> ordenIds);

    @Query("select count(p) from Pago p "
            + "where p.anulado = false and p.fechaPago >= :desde and p.fechaPago < :hasta")
    long cantidadValidaEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
