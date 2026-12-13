package cl.duoc.taller.presupuestos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosticoRepository extends JpaRepository<Diagnostico, Long> {

    List<Diagnostico> findByOrdenIdOrderByFechaAsc(Long ordenId);
}
