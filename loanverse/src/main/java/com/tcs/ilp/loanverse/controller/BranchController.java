package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.branch.BranchDto;
import com.tcs.ilp.loanverse.dto.branch.PincodeLocationDto;
import com.tcs.ilp.loanverse.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/branches")
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    public ApiResponse<List<BranchDto>> getBranches() {
        return ApiResponse.ok(branchService.getBranches(), "");
    }

    @GetMapping("/by-pincode/{pincode}")
    public ApiResponse<BranchDto> getBranchByPincode(@PathVariable String pincode) {
        return branchService.getBranchByPincode(pincode)
                .map(b -> ApiResponse.ok(b, ""))
                .orElseGet(() -> ApiResponse.error("NOT_FOUND", "No branch serves this pincode"));
    }

    @GetMapping("/pincode/{pincode}/location")
    public ApiResponse<PincodeLocationDto> getLocationByPincode(@PathVariable String pincode) {
        return branchService.getLocationByPincode(pincode)
                .map(loc -> ApiResponse.ok(loc, ""))
                .orElseGet(() -> ApiResponse.ok(
                        PincodeLocationDto.builder()
                                .pincode(pincode)
                                .serviceable(false)
                                .build(),
                        "Pincode not serviceable"));
    }
}
