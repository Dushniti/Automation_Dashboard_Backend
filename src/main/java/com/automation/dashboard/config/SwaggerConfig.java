package com.automation.dashboard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configures the Springdoc OpenAPI / Swagger UI metadata.
 *
 * <p>Swagger UI is accessible at: {@code /swagger-ui.html}
 * OpenAPI JSON spec:             {@code /v3/api-docs}
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI automationDashboardOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Automation Dashboard API")
                        .description("REST APIs for triggering, monitoring, and managing " +
                                "Selenium + Cucumber automation framework executions")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Automation Team")
                                .email("automation@company.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development"),
                        new Server().url("http://qa-server:8080").description("QA Environment")
                ));
    }
}
