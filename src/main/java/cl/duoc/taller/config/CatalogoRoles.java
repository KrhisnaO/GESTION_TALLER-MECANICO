package cl.duoc.taller.config;

import cl.duoc.taller.entity.Perfil;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.repository.PerfilRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(0)
public class CatalogoRoles implements CommandLineRunner {

    private final PerfilRepository perfiles;

    public CatalogoRoles(PerfilRepository perfiles) {
        this.perfiles = perfiles;
    }

    @Override
    public void run(String... args) {
        for (Rol rol : Rol.values()) {
            if (!perfiles.existsById(rol)) {
                perfiles.save(new Perfil(rol));
            }
        }
    }
}
