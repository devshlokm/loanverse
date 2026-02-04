//
//package com.tcs.ilp.loanverse.service;
//
//import com.tcs.ilp.loanverse.dto.admin.*;
//import com.tcs.ilp.loanverse.entity.*;
//import com.tcs.ilp.loanverse.entity.enums.UserRole;
//import com.tcs.ilp.loanverse.exception.ApiException;
//import com.tcs.ilp.loanverse.exception.ErrorCode;
//import com.tcs.ilp.loanverse.repo.AddressRepository;
//import com.tcs.ilp.loanverse.repo.CustomerProfileRepository;
//import com.tcs.ilp.loanverse.repo.LogRepository;
//import com.tcs.ilp.loanverse.repo.UserRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.*;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.OffsetDateTime;
//import java.util.List;
//import java.util.Optional;
//
//@Service
//@RequiredArgsConstructor
//public class AdminService {
//    private final UserRepository userRepository;
//    private final CustomerProfileRepository customerProfileRepository;
//    private final AddressRepository addressRepository;
//    private final LogRepository logRepository;
//    private final PasswordEncoder encoder;
//    private final LogService logService;
//
////
//
//    // --- US-28 add_new_user(data)
//    @Transactional("postgresTransactionManager")
//    public Long addNewUser(AddNewUserRequest req) {
//        var u = req.getUser();
//        // Uniqueness checks
//        if (userRepository.existsByEmail(u.getEmail())) throw new ApiException(ErrorCode.EMAIL_EXISTS, "Email exists");
//        if (userRepository.existsByPhone(u.getPhone())) throw new ApiException(ErrorCode.PHONE_EXISTS, "Phone exists");
//
//        // If customerProfile provided, uniqueness checks
//        if (req.getCustomerProfile() != null) {
//            var cp = req.getCustomerProfile();
//            if (customerProfileRepository.existsByPan(cp.getPan())) throw new ApiException(ErrorCode.PAN_EXISTS, "PAN exists");
//            if (customerProfileRepository.existsByAadhar(cp.getAadhar())) throw new ApiException(ErrorCode.AADHAR_EXISTS, "Aadhaar exists");
//        }
//
//        // Create User
//        UserRole role = UserRole.valueOf(u.getRole()); // must match enum
//        User user = User.builder()
//                .firstName(u.getFirstName())
//                .middleName(u.getMiddleName())
//                .lastName(u.getLastName())
//                .email(u.getEmail())
//                .phone(u.getPhone())
//                .passwordHashed(encoder.encode(u.getPassword()))
//                .role(role)
//                .status(u.getStatus() == null ? Boolean.TRUE : u.getStatus())
//                .createdAt(OffsetDateTime.now())
//                .resetPassword(Boolean.FALSE)
//                .build();
//        userRepository.save(user);
//
//        // Optional CustomerProfile
//        if (req.getCustomerProfile() != null) {
//            var cp = req.getCustomerProfile();
//            Address address = Address.builder()
//                    .addressLine1(cp.getAddress().getAddressLine1())
//                    .addressLine2(cp.getAddress().getAddressLine2())
//                    .pincode(cp.getAddress().getPincode())
//                    .city(cp.getAddress().getCity())
//                    .state(cp.getAddress().getState())
//                    .build();
//            addressRepository.save(address);
//
//            CustomerProfile profile = CustomerProfile.builder()
//                    .user(user)
//                    .dateOfBirth(cp.getDateOfBirth())
//                    .pan(cp.getPan())
//                    .aadhar(cp.getAadhar())
//                    .address(address)
//                    .updatedAt(OffsetDateTime.now())
//                    .build();
//            customerProfileRepository.save(profile);
//        }
//
//        // Log (actor unknown at this stage; TODO attach actor from token)
//        logService.log(user, "ADMIN_ADD_NEW_USER");
//
//        return user.getUserId();
//    }
//
//    // --- US-28 modify_user(id, data)
//    @Transactional("postgresTransactionManager")
//    public void modifyUser(ModifyUserRequest req) {
//        User user = userRepository.findById(req.getUserId())
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
//        if (req.getUpdates().getRole() != null) {
//            user.setRole(UserRole.valueOf(req.getUpdates().getRole()));
//        }
//        if (req.getUpdates().getStatus() != null) {
//            user.setStatus(req.getUpdates().getStatus());
//        }
//        if (req.getUpdates().getResetPassword() != null) {
//            user.setResetPassword(req.getUpdates().getResetPassword());
//        }
//        userRepository.save(user);
//        logService.log(user, "ADMIN_MODIFY_USER");
//    }
//
//    // --- US-28 archive_user(id) => status=false
//    @Transactional("postgresTransactionManager")
//    public void archiveUser(ArchiveUserRequest req) {
//        User user = userRepository.findById(req.getUserId())
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
//        user.setStatus(Boolean.FALSE);
//        userRepository.save(user);
//        logService.log(user, "ADMIN_ARCHIVE_USER");
//    }
//
//    // --- US-28 get_users(filter?)
//    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
//    public PageResponse<UserSummary> getUsers(GetUsersRequest req) {
//        int page = Optional.ofNullable(req.getPage()).orElse(1);
//        int size = Optional.ofNullable(req.getSize()).orElse(20);
//        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "userId"));
//
//        // Build Example (simple filtering)
//        User probe = new User();
//        if (req.getFilters() != null) {
//            if (req.getFilters().getRole() != null) {
//                probe.setRole(UserRole.valueOf(req.getFilters().getRole()));
//            }
//            if (req.getFilters().getStatus() != null) {
//                probe.setStatus(req.getFilters().getStatus());
//            }
//            if (req.getFilters().getEmail() != null) {
//                probe.setEmail(req.getFilters().getEmail());
//            }
//            if (req.getFilters().getPhone() != null) {
//                probe.setPhone(req.getFilters().getPhone());
//            }
//            // name contains handled manually below
//        }
//        ExampleMatcher matcher = ExampleMatcher.matchingAll()
//                .withIgnorePaths("userId", "passwordHashed", "createdAt", "resetPassword")
//                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
//                .withIgnoreCase();
//        Example<User> example = Example.of(probe, matcher);
//
//        Page<User> pageUsers = userRepository.findAll(example, pageable);
//
//        // name contains filter (first/last) post-filter if provided
//        List<UserSummary> mapped = pageUsers.getContent().stream()
//                .filter(u -> {
//                    if (req.getFilters() == null || req.getFilters().getName() == null) return true;
//                    String q = req.getFilters().getName().toLowerCase();
//                    return (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(q))
//                            || (u.getLastName() != null && u.getLastName().toLowerCase().contains(q));
//                })
//                .map(u -> UserSummary.builder()
//                        .userId(u.getUserId())
//                        .firstName(u.getFirstName())
//                        .middleName(u.getMiddleName())
//                        .lastName(u.getLastName())
//                        .email(u.getEmail())
//                        .phone(u.getPhone())
//                        .role(u.getRole().name())
//                        .status(u.getStatus())
//                        .build())
//                .toList();
//
//        return PageResponse.<UserSummary>builder()
//                .items(mapped)
//                .page(page)
//                .size(size)
//                .total(pageUsers.getTotalElements())
//                .build();
//    }
//
//    // --- US-30 get_logs(filter?)
//    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
//    public PageResponse<LogItem> getLogs(GetLogsRequest req) {
//        int page = Optional.ofNullable(req.getPage()).orElse(1);
//        int size = Optional.ofNullable(req.getSize()).orElse(20);
//        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "timeStamp"));
//
//        // Simple approach: fetch page and filter in memory if optional filters not supported by repo
//        Page<LogEntry> pg = logRepository.findAll(pageable);
//
//        var items = pg.getContent().stream().filter(le -> {
//            var f = req.getFilters();
//            if (f == null) return true;
//            boolean ok = true;
//            if (f.getUserId() != null) {
//                ok = ok && le.getUser() != null && f.getUserId().equals(le.getUser().getUserId());
//            }
//            if (f.getActionLike() != null && le.getAction() != null) {
//                ok = ok && le.getAction().toLowerCase().contains(f.getActionLike().toLowerCase());
//            }
//            if (f.getFrom() != null && le.getTimeStamp() != null) {
//                ok = ok && !le.getTimeStamp().isBefore(OffsetDateTime.parse(f.getFrom()));
//            }
//            if (f.getTo() != null && le.getTimeStamp() != null) {
//                ok = ok && !le.getTimeStamp().isAfter(OffsetDateTime.parse(f.getTo()));
//            }
//            return ok;
//        }).map(le -> LogItem.builder()
//                .logId(le.getLogId())
//                .userId(le.getUser() == null ? null : le.getUser().getUserId())
//                .action(le.getAction())
//                .timeStamp(le.getTimeStamp())
//                .build()
//        ).toList();
//
//        return PageResponse.<LogItem>builder()
//                .items(items)
//                .page(page)
//                .size(size)
//                .total(pg.getTotalElements())
//                .build();
//    }
//}



package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.admin.*;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.UserRole;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;


@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final BankEmployeeRepository bankEmployeeRepository;
    private final BranchRepository branchRepository;
    private final LogRepository logRepository;
    private final PasswordEncoder encoder;
    private final LogService logService;

    @Transactional("postgresTransactionManager")
    public Long addNewUser(AddNewUserRequest req) {
        var u = req.getUser();
        var be = req.getBankEmployee();

        // Validate role (bank users only)
        UserRole role;
        try {
            role = UserRole.valueOf(u.getRole());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid role");
        }
        if (role == UserRole.customer) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Admin can create only bank users (not customer)");
        }

        // Uniqueness checks
        if (userRepository.existsByEmail(u.getEmail())) throw new ApiException(ErrorCode.EMAIL_EXISTS, "Email exists");
        if (userRepository.existsByPhone(u.getPhone())) throw new ApiException(ErrorCode.PHONE_EXISTS, "Phone exists");

        // Validate branch
        Branch branch = branchRepository.findById(be.getBranchId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Branch not found"));
        String val = UUID.randomUUID().toString().replace("-","");
        log.info("New Password {}", val);
        // Create User
        User user = User.builder()
                .firstName(u.getFirstName())
                .middleName(u.getMiddleName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .passwordHashed(encoder.encode(val))
                .role(role)
                .status(u.getStatus() == null ? Boolean.TRUE : u.getStatus())
                .createdAt(OffsetDateTime.now())
                .resetPassword(Boolean.TRUE)
                .build();
        userRepository.save(user);

        // Create BankEmployee
        BankEmployee bankEmployee = BankEmployee.builder()
                .user(user)
                .branch(branch)
                .empDesignation(be.getEmpDesignation())
                .build();
        bankEmployeeRepository.save(bankEmployee);

        logService.log(user, "ADMIN_ADD_NEW_BANK_USER");
        return user.getUserId();
    }

    @Transactional("postgresTransactionManager")
    public void modifyUser(ModifyUserRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        var upd = req.getUpdates();
        if (upd.getRole() != null) {
            UserRole role;
            try {
                role = UserRole.valueOf(upd.getRole());
            } catch (IllegalArgumentException ex) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid role");
            }
            if (role == UserRole.customer) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "Cannot set role to customer for bank user");
            }
            user.setRole(role);
        }
        if (upd.getStatus() != null) user.setStatus(upd.getStatus());
        if (upd.getResetPassword() != null) {
            user.setResetPassword(upd.getResetPassword());
            if(upd.getResetPassword()){
                String val = UUID.randomUUID().toString().replace("-","");
                log.info("New Password {}", val);
                user.setPasswordHashed(encoder.encode(val));
            }

        }
        userRepository.save(user);

        // BankEmployee updates (optional)
        if (upd.getBankEmployee() != null) {
            var beUpd = upd.getBankEmployee();
            BankEmployee bankEmployee = bankEmployeeRepository.findById(user.getUserId())
                    .orElse(null);

            if (bankEmployee == null) {
                // Create if absent (if this user is a bank user)
                bankEmployee = BankEmployee.builder()
                        .user(user)
                        .build();
            }

            if (beUpd.getBranchId() != null) {
                Branch branch = branchRepository.findById(beUpd.getBranchId())
                        .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Branch not found"));
                bankEmployee.setBranch(branch);
            }
            if (beUpd.getEmpDesignation() != null) {
                bankEmployee.setEmpDesignation(beUpd.getEmpDesignation());
            }
            bankEmployeeRepository.save(bankEmployee);
        }

        logService.log(user, "ADMIN_MODIFY_BANK_USER");
    }


    @Transactional("postgresTransactionManager")
    public void archiveUser(ArchiveUserRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        user.setStatus(Boolean.FALSE);
        userRepository.save(user);
        logService.log(user, "ADMIN_ARCHIVE_USER");
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public PageResponse<UserSummary> getUsers(GetUsersRequest req) {
        int page = Optional.ofNullable(req.getPage()).orElse(1);
        int size = Optional.ofNullable(req.getSize()).orElse(20);
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "userId"));

        // Filter to bank users by default (exclude customers) unless filter explicitly asks otherwise.
        User probe = new User();
        ExampleMatcher matcher = ExampleMatcher.matchingAll()
                .withIgnorePaths("userId", "passwordHashed", "createdAt", "resetPassword")
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING)
                .withIgnoreCase();

        if (req.getFilters() != null) {
            var f = req.getFilters();
            if (f.getRole() != null) {
                try {
                    probe.setRole(UserRole.valueOf(f.getRole()));
                } catch (IllegalArgumentException ex) {
                    throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid role filter");
                }
            }
            if (f.getStatus() != null) probe.setStatus(f.getStatus());
            if (f.getEmail() != null) probe.setEmail(f.getEmail());
            if (f.getPhone() != null) probe.setPhone(f.getPhone());
        }

        // If no explicit role filter, default to excluding customers:
        Page<User> pageUsers = userRepository.findAll(Example.of(probe, matcher), pageable);
        List<UserSummary> mapped = pageUsers.getContent().stream()
                .filter(u -> req.getFilters() != null && req.getFilters().getName() != null
                        ? containsName(u, req.getFilters().getName())
                        : true)
                .filter(u -> (req.getFilters() != null && req.getFilters().getRole() != null)
                        || u.getRole() != UserRole.customer)
                .map(u -> UserSummary.builder()
                        .userId(u.getUserId())
                        .firstName(u.getFirstName())
                        .middleName(u.getMiddleName())
                        .lastName(u.getLastName())
                        .email(u.getEmail())
                        .phone(u.getPhone())
                        .role(u.getRole().name())
                        .status(u.getStatus())
                        .build())
                .toList();

        return PageResponse.<UserSummary>builder()
                .items(mapped)
                .page(page)
                .size(size)
                .total(pageUsers.getTotalElements())
                .build();
    }

    private boolean containsName(User u, String q) {
        if (q == null) return true;
        String needle = q.toLowerCase();
        return (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(needle))
                || (u.getLastName() != null && u.getLastName().toLowerCase().contains(needle));
    }

    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public PageResponse<LogItem> getLogs(GetLogsRequest req) {
        int page = Optional.ofNullable(req.getPage()).orElse(1);
        int size = Optional.ofNullable(req.getSize()).orElse(20);
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), size, Sort.by(Sort.Direction.DESC, "timeStamp"));

        Page<LogEntry> pg = logRepository.findAll(pageable);
        var items = pg.getContent().stream()
                .filter(le -> {
                    var f = req.getFilters();
                    if (f == null) return true;
                    boolean ok = true;
                    if (f.getUserId() != null) {
                        ok = ok && le.getUser() != null && f.getUserId().equals(le.getUser().getUserId());
                    }
                    if (f.getActionLike() != null && le.getAction() != null) {
                        ok = ok && le.getAction().toLowerCase().contains(f.getActionLike().toLowerCase());
                    }
                    if (f.getFrom() != null && le.getTimeStamp() != null) {
                        ok = ok && !le.getTimeStamp().isBefore(java.time.OffsetDateTime.parse(f.getFrom()));
                    }
                    if (f.getTo() != null && le.getTimeStamp() != null) {
                        ok = ok && !le.getTimeStamp().isAfter(java.time.OffsetDateTime.parse(f.getTo()));
                    }
                    return ok;
                })
                .map(le -> LogItem.builder()
                        .logId(le.getLogId())
                        .userId(le.getUser() == null ? null : le.getUser().getUserId())
                        .action(le.getAction())
                        .timeStamp(le.getTimeStamp())
                        .build())
                .toList();

        return PageResponse.<LogItem>builder()
                .items(items)
                .page(page)
                .size(size)
                .total(pg.getTotalElements())
                .build();
    }
}
