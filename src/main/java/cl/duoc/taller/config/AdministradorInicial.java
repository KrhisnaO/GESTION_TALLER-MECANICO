package cl.duoc.taller.config;

import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.repository.PerfilRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class AdministradorInicial implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(AdministradorInicial.class);

    private final UsuarioRepository usuarios;
    private final PerfilRepository perfiles;
    private final PasswordEncoder passwordEncoder;
    private final String clave;

    public AdministradorInicial(UsuarioRepository usuarios, PerfilRepository perfiles,
                                PasswordEncoder passwordEncoder,
                                @Value("${taller.admin-inicial.password:}") String clave) {
        this.usuarios = usuarios;
        this.perfiles = perfiles;
        this.passwordEncoder = passwordEncoder;
        this.clave = clave;
    }

    @Override
    public void run(String... args) {
        if (clave == null || clave.isBlank() || usuarios.count() > 0) {
            return;
        }
        if (clave.length() < 8) {
            LOG.warn("TALLER_ADMIN_PASSWORD debe tener al menos 8 caracteres; no se creó el administrador inicial");
            return;
        }
        Usuario admin = new Usuario();
        admin.setUsername("admin");
        admin.setNombre("Administración");
        admin.setPerfil(perfiles.obtener(Rol.ADMIN));
        admin.setPassword(passwordEncoder.encode(clave));
        usuarios.save(admin);
        LOG.info("Administrador inicial creado con el usuario 'admin'");
    }
}
