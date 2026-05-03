package com.customertimes.sfmigration.core.plan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.customertimes.sfmigration.core.org.OrgRef;
import java.util.List;
import org.junit.jupiter.api.Test;

class MigrationPlanTest {

    private static final OrgRef SOURCE = OrgRef.of("source");
    private static final OrgRef TARGET = OrgRef.of("target");

    @Test
    void rejects_same_source_and_target() {
        assertThatThrownBy(
                        () -> new MigrationPlan(SOURCE, SOURCE, List.of(ObjectPlan.of("Account"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("source and target must differ");
    }

    @Test
    void rejects_empty_object_list() {
        assertThatThrownBy(() -> new MigrationPlan(SOURCE, TARGET, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one object");
    }

    @Test
    void object_list_is_immutable() {
        MigrationPlan plan = new MigrationPlan(SOURCE, TARGET, List.of(ObjectPlan.of("Account")));
        assertThatThrownBy(() -> plan.objects().add(ObjectPlan.of("Contact")))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThat(plan.objects()).hasSize(1);
    }
}
