package cl.duoc.taller.portal;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnlaceClienteRepository extends JpaRepository<EnlaceCliente, Long> {

    Optional<EnlaceCliente> findByTokenHash(String tokenHash);

    List<EnlaceCliente> findByOrdenIdOrderByFechaCreacionDesc(Long ordenId);
}
