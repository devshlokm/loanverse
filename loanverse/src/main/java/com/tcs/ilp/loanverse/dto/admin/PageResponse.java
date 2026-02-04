
package com.tcs.ilp.loanverse.dto.admin;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PageResponse<T> {
    private List<T> items;
    private int page;      // 1-based
    private int size;
    private long total;
}
