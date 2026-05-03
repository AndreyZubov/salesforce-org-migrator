package com.customertimes.sfmigration.staging;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data repository for {@link IdMappingEntity}. */
public interface IdMappingRepository extends JpaRepository<IdMappingEntity, IdMappingEntity.PK> {}
