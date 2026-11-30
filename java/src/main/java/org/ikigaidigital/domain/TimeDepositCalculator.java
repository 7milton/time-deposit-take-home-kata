package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

/** Calculates one monthly interest increment for each deposit using the registered policies. */
public final class TimeDepositCalculator {
    private final List<InterestPolicy> policies;

    public TimeDepositCalculator(List<InterestPolicy> policies) {
        this.policies = List.copyOf(policies);
    }

    /**
     * Updates each deposit in place with the first applicable policy's monthly interest.
     * No interest is applied during the first 30 days. The interest increment is rounded
     * to cents using {@link RoundingMode#HALF_UP}; {@code days} is not changed, and each
     * subsequent call accrues again on the updated balance.
     *
     * @param deposits deposits whose balances are updated in place
     */
    public void updateBalance(List<TimeDeposit> deposits) {
        for (TimeDeposit deposit : deposits) {
            BigDecimal interest = roundedMonthlyInterest(deposit);
            deposit.setBalance(deposit.getBalance() + interest.doubleValue());
        }
    }

    /** Returns the monthly interest rounded to two decimal places by the original calculator's rules. */
    public BigDecimal roundedMonthlyInterest(TimeDeposit deposit) {
        return policyFor(deposit)
            .map(policy -> policy.roundedMonthlyInterest(deposit))
            .orElse(BigDecimal.ZERO.setScale(2));
    }

    /** Selects the same plan as the shared calculator and supplies the original SQL balance. */
    public BigDecimal interestToCredit(DepositForAccrual deposit) {
        TimeDeposit shared = new TimeDeposit(deposit.id(), deposit.planType(), deposit.balance().doubleValue(),
            deposit.days());
        return policyFor(shared)
            .map(policy -> policy.interestToCredit(shared, deposit.balance()))
            .orElse(BigDecimal.ZERO);
    }

    private Optional<InterestPolicy> policyFor(TimeDeposit deposit) {
        if (deposit.getDays() <= 30) {
            return Optional.empty();
        }
        return policies.stream()
            .filter(policy -> policy.appliesTo(deposit))
            .findFirst();
    }
}
