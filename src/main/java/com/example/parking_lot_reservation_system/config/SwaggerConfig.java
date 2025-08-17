package com.example.parking_lot_reservation_system.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI parkingLotOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Parking Lot API")
                        .description("API documentation for Smart Parking Lot Reservation System")
                        .version("1.0.0"));
    }
}

