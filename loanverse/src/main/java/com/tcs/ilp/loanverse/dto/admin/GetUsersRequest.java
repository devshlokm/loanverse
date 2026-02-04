
package com.tcs.ilp.loanverse.dto.admin;


import lombok.*;

@Data
public class GetUsersRequest {
    private Filters filters;
    private Integer page = 1;
    private Integer size = 20;

    @Data
    public static class Filters {
        private String role;       // enum string
        private Boolean status;
        private String email;      // contains match
        private String phone;      // exact 10-digit or contains
        private String name;       // contains on first/last
    }
}
