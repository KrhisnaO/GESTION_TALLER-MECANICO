package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByRut(String rut);

    @Query("select c from Cliente c "
            + "where locate(:texto, lower(c.nombre)) > 0 or locate(:texto, lower(c.rut)) > 0 "
            + "or exists (select v from Vehiculo v where v.cliente = c and locate(:texto, lower(v.patente)) > 0) "
            + "order by c.nombre")
    List<Cliente> buscar(@Param("texto") String texto);

    List<Cliente> findTop50ByOrderByNombre();
}
