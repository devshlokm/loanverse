
// src/main/java/com/tcs/ilp/loanverse/service/CollateralAdminService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.bank.CollateralListItemDto;
import com.tcs.ilp.loanverse.entity.Collateral;
import com.tcs.ilp.loanverse.entity.enums.CollateralStatus;
import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.CollateralRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CollateralAdminService {

    private final CollateralRepository collateralRepo;
    

    @Transactional
    public void issueNoc(Long collateralId) {
        var col = collateralRepo.findById(collateralId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Collateral not found"));
        var loan = col.getLoan();
        if (loan == null || loan.getStatus() != LoanStatusType.closed) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Loan not closed");
        }
        col.setStatus(CollateralStatus.released);
        collateralRepo.save(col);
    }

    @Transactional(readOnly = true)
    public Page<Collateral> getAuctionEligible(int page, int size) {
        return collateralRepo.findByStatus(CollateralStatus.eligible_for_auction, PageRequest.of(page, size));
    }

    /** Returns auction-eligible collaterals as DTOs (stable JSON, no lazy serialization). */
    @Transactional(readOnly = true)
    public Page<CollateralListItemDto> getAuctionEligibleAsDto(int page, int size) {
        Page<Collateral> p = getAuctionEligible(page, size);
        List<CollateralListItemDto> content = p.getContent().stream().map(this::toCollateralListItemDto).collect(Collectors.toList());
        return new PageImpl<>(content, p.getPageable(), p.getTotalElements());
    }

    private CollateralListItemDto toCollateralListItemDto(Collateral c) {
        return CollateralListItemDto.builder()
                .collateralId(c.getCollateralId())
                .collateralType(c.getCollateralType() != null ? c.getCollateralType().name() : null)
                .valuation(c.getValuation())
                .status(c.getStatus() != null ? c.getStatus().name() : null)
                .build();
    }
}
