package com.customertimes.sfmigration.staging;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * JPA entity for the {@code id_map} table. Composite primary key {@code (sobject, source_id)} maps
 * a record from the source org to its target-org counterpart.
 */
@Entity
@Table(name = "id_map")
@IdClass(IdMappingEntity.PK.class)
public class IdMappingEntity {

    @Id
    @Column(name = "sobject", nullable = false, length = 64)
    private String sobject;

    @Id
    @Column(name = "source_id", nullable = false, length = 18)
    private String sourceId;

    @Column(name = "target_id", nullable = false, length = 18)
    private String targetId;

    @Column(name = "migrated_at", nullable = false)
    private Instant migratedAt;

    protected IdMappingEntity() {
        // required by JPA
    }

    public IdMappingEntity(String sobject, String sourceId, String targetId, Instant migratedAt) {
        this.sobject = sobject;
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.migratedAt = migratedAt;
    }

    public String getSobject() {
        return sobject;
    }

    public String getSourceId() {
        return sourceId;
    }

    public String getTargetId() {
        return targetId;
    }

    public Instant getMigratedAt() {
        return migratedAt;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public void setMigratedAt(Instant migratedAt) {
        this.migratedAt = migratedAt;
    }

    /** Composite primary key for {@link IdMappingEntity}. */
    public static class PK implements Serializable {
        private String sobject;
        private String sourceId;

        public PK() {}

        public PK(String sobject, String sourceId) {
            this.sobject = sobject;
            this.sourceId = sourceId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PK pk)) return false;
            return Objects.equals(sobject, pk.sobject) && Objects.equals(sourceId, pk.sourceId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(sobject, sourceId);
        }
    }
}
