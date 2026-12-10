package com.douglasgd.peoplemanagement.shared.application;

import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import java.util.function.Supplier;

/** Test transaction runner that executes work immediately. */
public final class ImmediateTransactionRunner implements TransactionRunner {

    @Override
    public <T> T execute(Supplier<T> operation) {
        return operation.get();
    }
}
