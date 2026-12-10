package com.douglasgd.peoplemanagement.shared.application.port.out;

import java.time.Instant;

/** Supplies the current UTC instant to application operations. */
public interface CurrentTimeProvider {

    Instant now();
}
