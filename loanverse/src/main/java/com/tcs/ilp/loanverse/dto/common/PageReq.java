
// src/main/java/com/tcs/ilp/loanverse/dto/common/PageReq.java
package com.tcs.ilp.loanverse.dto.common;

import lombok.Data;

@Data
public class PageReq {
    private Integer page = 0;
    private Integer size = 20;
    private String sort = "createdAt,desc";
}
