package com.douglasgd.peoplemanagement.shared.infrastructure.correlation;

import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

@Component
public class CorrelationContext {
    private final ThreadLocal<UUID> value = new ThreadLocal<>();
    public UUID current() { UUID id = value.get(); return id == null ? UUID.randomUUID() : id; }
    public <T> T with(UUID id, Supplier<T> action) { value.set(id); try { return action.get(); } finally { value.remove(); } }
    public void with(UUID id, Runnable action) { with(id, () -> { action.run(); return null; }); }
}
