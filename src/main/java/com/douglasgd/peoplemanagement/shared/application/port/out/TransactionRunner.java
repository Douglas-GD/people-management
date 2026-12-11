package com.douglasgd.peoplemanagement.shared.application.port.out;

import java.util.function.Supplier;

/** Executes an application operation within an infrastructure-provided transaction boundary. */
public interface TransactionRunner {

    <T> T execute(Supplier<T> operation);
}
