package org.ikigaidigital.domain;

public final class StudentInterestPolicy extends AnnualRateInterestPolicy {
    public StudentInterestPolicy() {
        super("student", "0.03");
    }

    @Override
    boolean earnsInterest(int days) {
        return days < 366;
    }
}
