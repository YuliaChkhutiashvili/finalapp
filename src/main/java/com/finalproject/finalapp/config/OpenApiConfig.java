package com.finalproject.finalapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI finalAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FinalApp API")
                        .description("Spotify-ს მსგავსი აპლიკაციის API დოკუმენტაცია")
                        .version("v1.0")
                        .description("Enter JWT token obtained from /api/auth/login endpoint"));
    }
}
