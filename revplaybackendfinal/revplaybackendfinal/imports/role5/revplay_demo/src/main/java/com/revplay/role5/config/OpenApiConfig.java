package com.revplay.role5.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * SpringDoc OpenAPI (Swagger) configuration for Role 5 service.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI revplayRole5OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("RevPlay Role 5 – Playlists, Favorites & Audit API")
                        .description("""
                                **RevPlay Role 5** microservice.

                                Manages:
                                - 🎵 Playlists (CRUD, song management, reorder, visibility)
                                - ❤️ User Likes (songs and podcasts)
                                - 📋 Audit Logs (full governance with filter queries)

                                All endpoints return a standard `ApiResponse<T>` wrapper.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Kalyan – Role 5")
                                .email("kalyan@revplay.com"))
                        .license(new License()
                                .name("Internal Use Only")))
                .servers(List.of(
                        new Server().url("http://localhost:8085").description("Local Development")));
    }
}
