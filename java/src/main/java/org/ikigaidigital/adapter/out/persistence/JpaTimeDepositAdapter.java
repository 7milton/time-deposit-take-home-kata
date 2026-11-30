package org.ikigaidigital.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.ikigaidigital.application.TimeDepositView;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.DepositForAccrual;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class JpaTimeDepositAdapter implements TimeDepositRepository {
    private final TimeDepositJpaRepository deposits;
    private final TimeDepositEntityMapper mapper;

    /**
     * Locks deposits in ID order for the caller's accrual transaction.
     * The caller must keep the transaction open while crediting interest.
     *
     * @return deposits to be updated while their database rows remain locked
     */
    @Override
    public List<DepositForAccrual> lockAllForAccrual() {
        return deposits.findAllByOrderByIdAsc().stream()
            .map(mapper::toAccrual)
            .toList();
    }

    @Override
    public void creditInterest(int depositId, BigDecimal interest) {
        deposits.getReferenceById(depositId).creditInterest(interest);
    }

    @Override
    public List<TimeDepositView> findAll() {
        return deposits.findAllWithWithdrawalsByOrderByIdAsc().stream()
            .map(mapper::toView)
            .toList();
    }
}
