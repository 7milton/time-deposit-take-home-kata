package org.ikigaidigital.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataInitializer implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final TimeDepositJpaRepository deposits;
    private final WithdrawalJpaRepository withdrawals;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // The table can be empty, so lock it before checking whether another instance has seeded it.
        jdbc.execute("LOCK TABLE timeDeposits IN SHARE ROW EXCLUSIVE MODE");
        if (deposits.count() > 0) {
            return;
        }

        deposits.save(TimeDepositEntity.builder()
            .planType("student").balance(new BigDecimal("500.00")).days(100).build());
        deposits.save(TimeDepositEntity.builder()
            .planType("premium").balance(new BigDecimal("10000.00")).days(60).build());

        TimeDepositEntity basic = deposits.save(TimeDepositEntity.builder()
            .planType("basic").balance(new BigDecimal("1000.00")).days(45).build());
        withdrawals.save(WithdrawalEntity.builder()
            .deposit(basic).amount(new BigDecimal("25.00")).date(LocalDate.of(2026, 1, 15)).build());
    }
}
