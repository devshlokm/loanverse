
package com.tcs.ilp.loanverse.dto.admin;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserSummary {
    private Long userId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String phone;
    private String role;   // enum as string
    private Boolean status;
}
