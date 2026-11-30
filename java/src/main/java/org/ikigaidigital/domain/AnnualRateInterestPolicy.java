package org.ikigaidigital.domain;

import org.ikigaidigital.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Common arithmetic for plans that credit one twelfth of an annual rate. */
abstract class AnnualRateInterestPolicy implements InterestPolicy {
    private static final BigDecimal MONTHS_PER_YEAR = BigDecimal.valueOf(12);
    private final String planType;
    private final BigDecimal annualRate;

    AnnualRateInterestPolicy(String planType, String annualRate) {
        this.planType = planType;
        this.annualRate = new BigDecimal(annualRate);
    }

    @Override
    public boolean appliesTo(TimeDeposit deposit) {
        return deposit.getPlanType().equals(planType);
    }

    boolean earnsInterest(int days) {
        return true;
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit) {
        return earnsInterest(deposit.getDays()) ? deposit.getBalance() * annualRate.doubleValue() / 12 : 0;
    }

    @Override
    public BigDecimal interestToCredit(TimeDeposit deposit, BigDecimal exactBalance) {
        if (!earnsInterest(deposit.getDays())) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal annualInterest = exactBalance.multiply(annualRate);
        BigDecimal halfUp = annualInterest.divide(MONTHS_PER_YEAR, 2, RoundingMode.HALF_UP);
        BigDecimal halfDown = annualInterest.divide(MONTHS_PER_YEAR, 2, RoundingMode.HALF_DOWN);
        if (halfUp.equals(halfDown)) {
            return halfUp;
        }

        // At an exact half-cent both neighbours are equally near. Choose the one
        // closest to the starter's result even if double has lost several cents.
        BigDecimal legacy = roundedMonthlyInterest(deposit);
        return legacy.abs().compareTo(halfUp.abs()) >= 0 ? halfUp : halfDown;
    }
}
