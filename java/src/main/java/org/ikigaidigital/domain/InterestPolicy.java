package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Plan-specific interest strategy. The calculator applies the first matching policy
 * after the common 30-day waiting period, even if that policy returns zero interest.
 */
public interface InterestPolicy {
    /**
     * Indicates whether this policy handles the deposit's plan type.
     * Day-based eligibility for that plan is evaluated in {@link #monthlyInterest(TimeDeposit)}.
     *
     * @param deposit deposit to check
     * @return whether this policy handles the deposit
     */
    boolean appliesTo(TimeDeposit deposit);

    /**
     * Calculates the unrounded interest increment without changing the deposit.
     * The calculator rounds the increment and updates the balance.
     * Existing plans divide the stated rates by 12, matching the original calculator.
     * Preserving that behavior takes precedence over the assignment's monthly-rate wording.
     *
     * @param deposit deposit on which interest is calculated
     * @return monthly interest increment, or zero when the plan is not yet eligible
     */
    double monthlyInterest(TimeDeposit deposit);

    /** Rounds the shared model's floating-point interest exactly as the starter does. */
    default BigDecimal roundedMonthlyInterest(TimeDeposit deposit) {
        return new BigDecimal(monthlyInterest(deposit)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Override to calculate interest directly on the stored decimal balance. */
    default BigDecimal interestToCredit(TimeDeposit deposit, BigDecimal exactBalance) {
        return roundedMonthlyInterest(deposit);
    }
}
