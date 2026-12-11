package com.douglasgd.peoplemanagement.shared.application;

import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import java.util.function.Supplier;

/** Test transaction runner that records each application write boundary. */
public final class CountingTransactionRunner implements TransactionRunner {

    private int executionCount;

    @Override
    public <T> T execute(Supplier<T> operation) {
        executionCount++;
        return operation.get();
    }

    public int executionCount() {
        return executionCount;
    }
}
