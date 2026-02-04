
// src/main/java/com/tcs/ilp/loanverse/service/BankLoanQueryService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.bank.*;
import com.tcs.ilp.loanverse.entity.Loan;
import com.tcs.ilp.loanverse.repo.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BankLoanQueryService {
    private final LoanRepository loanRepo;

    private Pageable toPageable(Integer page, Integer size, String sort) {
        if (sort == null || !sort.contains(",")) return PageRequest.of(page, size);
        String[] s = sort.split(",");
        return PageRequest.of(page, size, Sort.by("desc".equalsIgnoreCase(s[1]) ? Sort.Direction.DESC : Sort.Direction.ASC, s[0]));
    }

    @Transactional(readOnly = true)
    public Page<Loan> getLoans(LoanFilterRequest req) {
        return loanRepo.search(
                req.getUserId(),
                req.getBranchId(),
                req.getStatus() == null ? null : req.getStatus().name(),
                req.getFrom(),
                req.getTo(),
                req.getMinOutstanding(),
                req.getMaxOutstanding(),
                req.getLtvMin(),
                req.getLtvMax(),
                toPageable(req.getPage(), req.getSize(), req.getSort())
        );
    }

    @Transactional(readOnly = true)
    public Page<Loan> getRepaymentHealth(RepaymentHealthFilterRequest req) {
        // This is just a specific filter on status buckets (delay, npa)
        return loanRepo.search(
                null,
                req.getBranchId(),
                req.getStatus() == null ? null : req.getStatus().name(),
                req.getFrom(),
                req.getTo(),
                null, null,
                null, null,
                PageRequest.of(req.getPage(), req.getSize(), Sort.by(Sort.Direction.DESC, "createdAt"))
        );
    }
}
