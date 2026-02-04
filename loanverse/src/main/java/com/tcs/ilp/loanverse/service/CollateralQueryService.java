
// src/main/java/com/tcs/ilp/loanverse/service/CollateralQueryService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.bank.CollateralFilterRequest;
import com.tcs.ilp.loanverse.entity.Collateral;
import com.tcs.ilp.loanverse.repo.CollateralRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CollateralQueryService {
    private final CollateralRepository repo;

    private Pageable toPageable(Integer page, Integer size, String sort) {
        if (sort == null || !sort.contains(",")) return PageRequest.of(page, size);
        String[] s = sort.split(",");
        return PageRequest.of(page, size, Sort.by("desc".equalsIgnoreCase(s[1]) ? Sort.Direction.DESC : Sort.Direction.ASC, s[0]));
    }

    @Transactional(readOnly = true)
    public Page<Collateral> getCollaterals(CollateralFilterRequest req) {
        return repo.search(
                req.getStatus(),
                req.getType(),
                req.getBranchId(),
                req.getMinValuation(),
                req.getMaxValuation(),
                req.getFrom(),
                req.getTo(),
                req.getHasLoan(),
                toPageable(req.getPage(), req.getSize(), req.getSort())
        );
    }
}
