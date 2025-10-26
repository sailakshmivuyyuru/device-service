package com.example.device_service.common.config;

import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@RequiredArgsConstructor
public class FlyWayConfig {
    private final Environment environment;
    
    @Bean(initMethod = "migrate")
    @ConditionalOnProperty(value = "spring.flyway.enabled", havingValue = "true", matchIfMissing = true)
    public Flyway flyway(DataSource dataSource) {
        return Flyway.configure()
                .dataSource(dataSource)
                .locations(environment.getRequiredProperty("spring.flyway.locations"))
                .baselineOnMigrate(true)
                .load();
    }
}
