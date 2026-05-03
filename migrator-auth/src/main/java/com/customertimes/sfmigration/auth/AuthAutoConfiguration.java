package com.customertimes.sfmigration.auth;

import com.customertimes.sfmigration.core.port.AuthPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Wires the JWT Bearer token provider as the default {@link AuthPort}. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(MigratorOrgsProperties.class)
public class AuthAutoConfiguration {

    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    AuthPort authPort(
            MigratorOrgsProperties properties,
            RestClient.Builder restClientBuilder,
            Clock clock,
            ObjectMapper objectMapper) {
        return new JwtBearerTokenProvider(properties, restClientBuilder, clock, objectMapper);
    }
}
