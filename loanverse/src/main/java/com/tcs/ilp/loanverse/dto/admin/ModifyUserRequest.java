//
//package com.tcs.ilp.loanverse.dto.admin;
//
//import jakarta.validation.constraints.*;
//import lombok.*;
//
//@Data
//public class ModifyUserRequest {
//    @NotBlank private String token;
//    @NotNull  private Long userId;
//    @NotNull  private Updates updates;
//
//    @Data
//    public static class Updates {
//        private String role;     // optional
//        private Boolean status;  // optional
//        private Boolean resetPassword; // optional (sets reset_password flag)
//    }
//}


package com.tcs.ilp.loanverse.dto.admin;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ModifyUserRequest {
    @NotNull  private Long userId;
    @NotNull  private Updates updates;

    @Data
    public static class Updates {
        private String role;          // optional: admin|management|loan_officer|field_officer
        private Boolean status;       // optional
        private Boolean resetPassword;// optional
        private BankEmployeeUpdate bankEmployee; // optional
    }

    @Data
    public static class BankEmployeeUpdate {
        private Long branchId;        // optional
        private String empDesignation;// optional
    }
}
