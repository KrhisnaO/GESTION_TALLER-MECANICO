package cl.duoc.taller.entity;

import cl.duoc.taller.enums.Rol;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ROL")
public class Perfil {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Rol codigo;

    @Column(nullable = false, length = 40)
    private String nombre;

    protected Perfil() {
    }

    public Perfil(Rol codigo) {
        this.codigo = codigo;
        this.nombre = codigo.getEtiqueta();
    }

    public Rol getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
}
