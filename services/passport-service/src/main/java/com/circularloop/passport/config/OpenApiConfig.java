package com.circularloop.passport.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI passportOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("CircularLoop Digital Product Passport API")
                        .version("1.0.0")
                        .description(
                                "An immutable, append-only device and harvested-part lifecycle diary."));
    }
}
