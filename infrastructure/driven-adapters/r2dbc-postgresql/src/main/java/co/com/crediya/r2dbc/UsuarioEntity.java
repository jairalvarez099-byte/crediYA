// HU-01 | PASO 10 | CAPA: SALIDA
// Representa la tabla usuarios. Está separada de User para no ensuciar el dominio.
package co.com.crediya.r2dbc;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidad de persistencia (tabla "usuarios"). Vive en infraestructura,
 * separada del modelo de dominio User.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// Tabla a la que corresponde
@Table("usuarios")
public class UsuarioEntity {

    // Llave primaria: si es null, Spring Data hace INSERT
    @Id
    private Long id;

    @Column("nombres")
    private String nombres;

    @Column("apellidos")
    private String apellidos;

    // @Column conecta el atributo Java con la columna SQL
    @Column("fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column("direccion")
    private String direccion;

    @Column("telefono")
    private String telefono;

    @Column("correo_electronico")
    private String correoElectronico;

    @Column("salario_base")
    private BigDecimal salarioBase;
}
