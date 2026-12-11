package com.douglasgd.peoplemanagement.shared.application.port.out;

import java.util.UUID;

/** Supplies one correlation identifier for an application operation. */
public interface CorrelationIdProvider {

    UUID next();
}
