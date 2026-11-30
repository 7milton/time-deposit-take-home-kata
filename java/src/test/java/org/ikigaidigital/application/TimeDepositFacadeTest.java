package org.ikigaidigital.application;

import org.ikigaidigital.application.port.in.TimeDepositUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.BasicInterestPolicy;
import org.ikigaidigital.domain.DepositForAccrual;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositFacadeTest {
    @Test
    void runsUseCaseWithAnInMemoryRepository() {
        TimeDepositRepository repository = new TimeDepositRepository() {
            private BigDecimal persistedBalance = new BigDecimal("1000.00");

            @Override
            public List<DepositForAccrual> lockAllForAccrual() {
                return List.of(new DepositForAccrual(1, "basic", persistedBalance, 45));
            }

            @Override
            public void creditInterest(int depositId, BigDecimal interest) {
                assertThat(depositId).isEqualTo(1);
                persistedBalance = persistedBalance.add(interest);
            }

            @Override
            public List<TimeDepositView> findAll() {
                return List.of(new TimeDepositView(1, "basic", persistedBalance, 45, List.of()));
            }
        };
        TimeDepositUseCase facade = new TimeDepositFacade(repository,
            new TimeDepositCalculator(List.of(new BasicInterestPolicy())));

        facade.accrueAllBalances();
        facade.accrueAllBalances();

        assertThat(facade.listDeposits()).singleElement().satisfies(deposit -> {
            assertThat(deposit.balance()).isEqualByComparingTo("1001.66");
            assertThat(deposit.days()).isEqualTo(45);
        });
    }
}
