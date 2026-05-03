package com.customertimes.sfmigration.core.schema;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SObjectDescriptorTest {

    @Test
    void reference_targets_de_duplicate_and_skip_self_references() {
        FieldDescriptor parentLookup =
                new FieldDescriptor(
                        "ParentId",
                        "reference",
                        true,
                        true,
                        true,
                        false,
                        false,
                        false,
                        List.of("Account"));
        FieldDescriptor ownerLookup =
                new FieldDescriptor(
                        "OwnerId",
                        "reference",
                        true,
                        true,
                        false,
                        false,
                        false,
                        false,
                        List.of("User"));
        FieldDescriptor polymorphic =
                new FieldDescriptor(
                        "WhoId",
                        "reference",
                        true,
                        true,
                        true,
                        false,
                        false,
                        false,
                        List.of("Lead", "Contact"));
        FieldDescriptor name =
                new FieldDescriptor(
                        "Name", "string", true, true, false, false, false, false, List.of());

        SObjectDescriptor account =
                new SObjectDescriptor(
                        "Account",
                        "Account",
                        true,
                        true,
                        true,
                        false,
                        List.of(parentLookup, ownerLookup, polymorphic, name));

        // Self-reference (Account -> Account) is filtered out so the topological
        // sort is not blocked by trivial cycles.
        assertThat(account.referenceTargets()).containsExactlyInAnyOrder("User", "Lead", "Contact");
    }
}
