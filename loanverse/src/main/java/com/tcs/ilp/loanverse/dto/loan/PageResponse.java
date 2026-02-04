
// src/main/java/com/tcs/ilp/loanverse/dto/loan/PageResponse.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class PageResponse<T> {
    private List<T> items;
    private Integer page;     // 1-based outward
    private Integer size;
    private Long total;
}
