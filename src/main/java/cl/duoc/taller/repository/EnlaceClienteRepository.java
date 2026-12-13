package cl.duoc.taller.repository;

import cl.duoc.taller.entity.EnlaceCliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnlaceClienteRepository extends JpaRepository<EnlaceCliente, Long> {

    Optional<EnlaceCliente> findByTokenHash(String tokenHash);

    List<EnlaceCliente> findByOrdenIdOrderByFechaCreacionDesc(Long ordenId);

    List<EnlaceCliente> findByOrdenIdAndRevocadoFalseOrderByFechaCreacionDesc(Long ordenId);
}
