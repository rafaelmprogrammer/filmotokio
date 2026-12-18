package pt.filmotokio.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação Swagger/OpenAPI da API REST.
 * Disponível em /api/swagger-ui.html (caminho definido em application.properties).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI filmotokioOpenAPI() {

        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                // Metadados descritivos, mostrados no topo da página do Swagger
                .info(new Info()
                        .title("FilmoTokio API")
                        .description("API REST do projeto final FilmoTokio — login JWT, criação e listagem de críticas.")
                        .version("1.0"))
                // Define um esquema de autenticação Bearer JWT, que faz aparecer
                // o botão "Authorize" no Swagger — permite testar os endpoints
                // protegidos diretamente na página, sem precisar do Postman.
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}