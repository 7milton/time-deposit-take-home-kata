package org.ikigaidigital.domain;

public final class BasicInterestPolicy extends AnnualRateInterestPolicy {
    public BasicInterestPolicy() {
        super("basic", "0.01");
    }
}
