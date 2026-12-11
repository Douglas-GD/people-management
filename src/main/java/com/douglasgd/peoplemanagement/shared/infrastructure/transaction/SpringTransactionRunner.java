package com.douglasgd.peoplemanagement.shared.infrastructure.transaction;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import com.douglasgd.peoplemanagement.shared.application.port.out.TransactionRunner;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionTemplate;

/** Infrastructure transaction boundary for application write operations. */
public final class SpringTransactionRunner implements TransactionRunner {

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "Spring-managed transaction collaborator.")
    private final TransactionTemplate transactionTemplate;

    public SpringTransactionRunner(TransactionTemplate transactionTemplate) {
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public <T> T execute(Supplier<T> operation) {
        return transactionTemplate.execute(status -> operation.get());
    }
}
