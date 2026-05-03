package com.customertimes.sfmigration.staging;

import com.customertimes.sfmigration.core.port.IdMappingPort;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

/** JPA-backed implementation of {@link IdMappingPort}. */
public class JpaIdMappingAdapter implements IdMappingPort {

    private final IdMappingRepository repository;
    private final Clock clock;

    public JpaIdMappingAdapter(IdMappingRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(String sobject, String sourceId, String targetId) {
        IdMappingEntity entity =
                new IdMappingEntity(sobject, sourceId, targetId, Instant.now(clock));
        repository.save(entity);
    }

    @Override
    @Transactional
    public void recordAll(String sobject, Map<String, String> sourceToTarget) {
        Instant now = Instant.now(clock);
        List<IdMappingEntity> batch = new ArrayList<>(sourceToTarget.size());
        for (Map.Entry<String, String> e : sourceToTarget.entrySet()) {
            batch.add(new IdMappingEntity(sobject, e.getKey(), e.getValue(), now));
        }
        repository.saveAll(batch);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> targetIdFor(String sobject, String sourceId) {
        return repository
                .findById(new IdMappingEntity.PK(sobject, sourceId))
                .map(IdMappingEntity::getTargetId);
    }
}
