
package com.tcs.ilp.loanverse.dto.admin;


import lombok.*;

@Data
public class GetLogsRequest {
//    @NotBlank private String token;
    private Filters filters;
    private Integer page = 1;
    private Integer size = 20;

    @Data
    public static class Filters {
        private Long userId;       // optional
        private String from;       // ISO date-time string
        private String to;         // ISO date-time string
        private String actionLike; // contains
    }
}
