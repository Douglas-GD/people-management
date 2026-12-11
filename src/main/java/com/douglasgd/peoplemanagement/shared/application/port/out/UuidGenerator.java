package com.douglasgd.peoplemanagement.shared.application.port.out;

import java.util.UUID;

/** Supplies identifiers before an aggregate is persisted. */
public interface UuidGenerator {

    UUID next();
}
