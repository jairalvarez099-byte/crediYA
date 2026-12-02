// HU-01 | PASO 14 | CAPA: CONFIGURACIÓN
// Registra los casos de uso en Spring sin ponerles anotaciones.
package co.com.crediya.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(basePackages = "co.com.crediya.usecase",
        includeFilters = {
                // Toda clase cuyo nombre termine en UseCase se vuelve un bean
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "^.+UseCase$")
        },
        useDefaultFilters = false)
public class UseCasesConfig {
}
