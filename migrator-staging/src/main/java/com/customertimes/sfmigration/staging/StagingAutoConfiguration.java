package com.customertimes.sfmigration.staging;

import com.customertimes.sfmigration.core.port.IdMappingPort;
import java.time.Clock;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** Wires the Postgres staging layer as the default {@link IdMappingPort}. */
@Configuration(proxyBeanMethods = false)
@EntityScan(basePackageClasses = IdMappingEntity.class)
@EnableJpaRepositories(basePackageClasses = IdMappingRepository.class)
public class StagingAutoConfiguration {

    @Bean
    IdMappingPort idMappingPort(IdMappingRepository repository, Clock clock) {
        return new JpaIdMappingAdapter(repository, clock);
    }
}
