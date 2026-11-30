package org.ikigaidigital.application.port.out;

import org.ikigaidigital.application.TimeDepositView;
import org.ikigaidigital.domain.DepositForAccrual;

import java.math.BigDecimal;
import java.util.List;

/** Persistence operations required by the time-deposit use cases. */
public interface TimeDepositRepository {
    /** Loads existing deposits with row locks held by the caller's accrual transaction. */
    List<DepositForAccrual> lockAllForAccrual();

    /** Adds the rounded interest to the locked deposit's exact decimal balance. */
    void creditInterest(int depositId, BigDecimal interest);

    List<TimeDepositView> findAll();
}
