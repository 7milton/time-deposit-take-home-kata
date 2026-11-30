package org.ikigaidigital.adapter.out.persistence;

import org.ikigaidigital.application.TimeDepositView;
import org.ikigaidigital.application.WithdrawalView;
import org.ikigaidigital.domain.DepositForAccrual;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING,
    unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimeDepositEntityMapper {
    DepositForAccrual toAccrual(TimeDepositEntity entity);

    TimeDepositView toView(TimeDepositEntity entity);

    WithdrawalView toWithdrawalView(WithdrawalEntity entity);
}
