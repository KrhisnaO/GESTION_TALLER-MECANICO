package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Cliente;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByRut(String rut);

    @Query("select distinct c from Cliente c left join c.vehiculos v "
            + "where lower(c.nombre) like lower(concat('%', :q, '%')) "
            + "or c.rut like concat('%', :q, '%') "
            + "or upper(v.patente) like upper(concat('%', :q, '%')) "
            + "order by c.nombre")
    List<Cliente> buscar(@Param("q") String q);

    List<Cliente> findTop50ByOrderByNombre();
}
