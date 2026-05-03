package com.customertimes.sfmigration.staging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class JpaIdMappingAdapterTest {

    private final IdMappingRepository repository = Mockito.mock(IdMappingRepository.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-05-03T12:00:00Z"), ZoneOffset.UTC);
    private final JpaIdMappingAdapter adapter = new JpaIdMappingAdapter(repository, clock);

    @Test
    void record_persists_a_single_mapping_with_current_timestamp() {
        adapter.record("Account", "001SRC", "001TGT");

        ArgumentCaptor<IdMappingEntity> captor = ArgumentCaptor.forClass(IdMappingEntity.class);
        verify(repository).save(captor.capture());
        IdMappingEntity saved = captor.getValue();
        assertThat(saved.getSobject()).isEqualTo("Account");
        assertThat(saved.getSourceId()).isEqualTo("001SRC");
        assertThat(saved.getTargetId()).isEqualTo("001TGT");
        assertThat(saved.getMigratedAt()).isEqualTo(clock.instant());
    }

    @Test
    void record_all_persists_in_a_single_save_all_call() {
        adapter.recordAll("Contact", Map.of("003A", "003X", "003B", "003Y"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<IdMappingEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(captor.capture());
        assertThat(captor.getValue())
                .extracting(IdMappingEntity::getSourceId, IdMappingEntity::getTargetId)
                .containsExactlyInAnyOrder(tuple("003A", "003X"), tuple("003B", "003Y"));
    }

    @Test
    void target_id_for_returns_empty_when_unknown() {
        when(repository.findById(any())).thenReturn(Optional.empty());
        assertThat(adapter.targetIdFor("Account", "001MISSING")).isEmpty();
    }

    private static org.assertj.core.groups.Tuple tuple(Object... values) {
        return org.assertj.core.api.Assertions.tuple(values);
    }
}
