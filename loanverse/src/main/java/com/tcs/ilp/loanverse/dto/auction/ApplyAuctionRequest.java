
// src/main/java/com/tcs/ilp/loanverse/dto/auction/ApplyAuctionRequest.java
package com.tcs.ilp.loanverse.dto.auction;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ApplyAuctionRequest {
    @NotNull
    private Long auctionId;
    @NotBlank
    private String netWorthCertificateDocument;
    @NotBlank
    private String identityProofDocument;
    @NotNull
    private Boolean termsAndCondition;
    private String state; // optional json
}
