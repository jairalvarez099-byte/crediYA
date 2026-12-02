// HU-01 | PASO 2 | CAPA: ENTRADA
// DTO: forma del JSON que envía el cliente. Es un record, por eso es inmutable.
package co.com.crediya.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato de entrada del endpoint POST /api/v1/usuarios (JSON en snake_case, como indica la HU).
 */
@Schema(description = "Datos para registrar un usuario/solicitante")
public record RegistrarUsuarioRequest(
        @Schema(example = "Ana María", requiredMode = Schema.RequiredMode.REQUIRED)
        String nombres,
        @Schema(example = "Pérez Gómez", requiredMode = Schema.RequiredMode.REQUIRED)
        String apellidos,
        // @JsonProperty traduce el nombre del JSON (snake_case) al de Java (camelCase)
        @JsonProperty("fecha_nacimiento") @Schema(example = "1995-05-20")
        LocalDate fechaNacimiento,
        @Schema(example = "Calle 10 # 20-30")
        String direccion,
        @Schema(example = "3001234567")
        String telefono,
        @JsonProperty("correo_electronico")
        @Schema(example = "ana.perez@correo.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String correoElectronico,
        // BigDecimal porque es dinero: double tiene errores de redondeo
        @JsonProperty("salario_base")
        @Schema(example = "3500000", minimum = "0", maximum = "15000000", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal salarioBase
) {
}
