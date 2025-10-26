package com.example.device_service.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info =
                @Info(
                        title = "Devices API",
                        version = "v1",
                        description = "REST API for managing registered devices."),
        servers = {@Server(url = "http://localhost:8080", description = "Local environment")})
public class OpenApiConfiguration {}
