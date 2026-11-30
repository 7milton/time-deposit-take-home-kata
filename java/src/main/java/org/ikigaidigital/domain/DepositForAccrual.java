package org.ikigaidigital.domain;

import java.math.BigDecimal;

/** The balance and plan details read under a write lock for monthly accrual. */
public record DepositForAccrual(int id, String planType, BigDecimal balance, int days) {
}
