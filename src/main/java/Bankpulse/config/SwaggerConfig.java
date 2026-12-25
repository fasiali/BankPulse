package Bankpulse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI bankPulseAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("BankPulse API")
                        .version("1.0")
                        .description(
                                "Banking and Transaction Management System. "
                                        + "REST APIs for accounts, deposits, withdrawals, "
                                        + "fund transfers and transaction history."
                        ))
                .addSecurityItem(
                        new SecurityRequirement().addList("ApiKeyAuth")
                )
                .components(new Components()
                        .addSecuritySchemes("ApiKeyAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("X-API-KEY")
                        ));
    }
}