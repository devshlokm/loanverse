package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.branch.BranchDto;
import com.tcs.ilp.loanverse.dto.branch.PincodeLocationDto;
import com.tcs.ilp.loanverse.entity.Branch;
import com.tcs.ilp.loanverse.repo.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;

    public List<BranchDto> getBranches() {
        return branchRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<BranchDto> getBranchByPincode(String pincode) {
        return branchRepository.findByServiceablePincode(pincode)
                .map(this::toDto);
    }

    /**
     * Resolve state and city from the branch that services this pincode.
     * Used to validate servicability and to pre-fill/validate address during registration.
     */
    public Optional<PincodeLocationDto> getLocationByPincode(String pincode) {
        return branchRepository.findByServiceablePincode(pincode)
                .map(b -> PincodeLocationDto.builder()
                        .pincode(pincode)
                        .city(b.getCity())
                        .state(b.getState())
                        .serviceable(true)
                        .build());
    }

    /**
     * Returns true if the given pincode is serviceable by any branch.
     */
    public boolean isServiceable(String pincode) {
        return branchRepository.findByServiceablePincode(pincode).isPresent();
    }

    private BranchDto toDto(Branch b) {
        return BranchDto.builder()
                .branchId(b.getBranchId())
                .branchName(b.getBranchName())
                .branchAddress(b.getBranchAddress())
                .city(b.getCity())
                .state(b.getState())
                .build();
    }
}
