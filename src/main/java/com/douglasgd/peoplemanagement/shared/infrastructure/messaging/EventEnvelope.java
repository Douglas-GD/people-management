package com.douglasgd.peoplemanagement.shared.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public record EventEnvelope(
        UUID eventId, String eventType, int eventVersion, String aggregateType, UUID aggregateId,
        long aggregateVersion, Instant occurredAt, UUID correlationId, JsonNode payload) {

    public static EventEnvelope from(JsonNode node) {
        return new EventEnvelope(UUID.fromString(node.required("eventId").asString()),
                node.required("eventType").asString(), node.required("eventVersion").asInt(),
                node.required("aggregateType").asString(), UUID.fromString(node.required("aggregateId").asString()),
                node.required("aggregateVersion").asLong(), Instant.parse(node.required("occurredAt").asString()),
                UUID.fromString(node.required("correlationId").asString()), node.required("payload"));
    }
}
