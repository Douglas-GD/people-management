package com.douglasgd.peoplemanagement.shared.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class PersistenceExceptionMapperTest {

    @Test
    void shouldPropagateSerializationFailureWithoutConvertingItToBusinessConflict() {
        IllegalStateException serializationFailure = new IllegalStateException("Outbox event envelope could not be serialized.");

        RuntimeException mapped = PersistenceExceptionMapper.map(serializationFailure);

        assertSame(serializationFailure, mapped);
    }
}
