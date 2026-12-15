package cl.duoc.taller.repository;

import cl.duoc.taller.entity.Perfil;
import cl.duoc.taller.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, Rol> {

    default Perfil obtener(Rol rol) {
        return findById(rol).orElseThrow(() -> new IllegalStateException("Falta el rol " + rol + " en la tabla ROL"));
    }
}
