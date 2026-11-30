package org.ikigaidigital.domain;

public final class PremiumInterestPolicy extends AnnualRateInterestPolicy {
    public PremiumInterestPolicy() {
        super("premium", "0.05");
    }

    @Override
    boolean earnsInterest(int days) {
        return days > 45;
    }
}
