package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.auth.RegisterSendOtpRequest;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.UserRole;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class RegistrationService {
    private final UserRepository userRepo;
    private final CustomerProfileRepository profileRepo;
    private final AddressRepository addressRepo;
    private final BranchRepository branchRepo;
    private final PasswordEncoder encoder;

    public void verifyRegistration(RegisterSendOtpRequest req) {
        var u = req.getUser();
        var cp = req.getCustomerProfile();
        if (userRepo.existsByEmail(u.getEmail())) throw new ApiException(ErrorCode.EMAIL_EXISTS, "Email exists");
        if (userRepo.existsByPhone(u.getPhone())) throw new ApiException(ErrorCode.PHONE_EXISTS, "Phone exists");
        if (profileRepo.existsByPan(cp.getPan())) throw new ApiException(ErrorCode.PAN_EXISTS, "PAN exists");
        if (profileRepo.existsByAadhar(cp.getAadhar())) throw new ApiException(ErrorCode.AADHAR_EXISTS, "Aadhaar exists");
        String pincode = cp.getAddress() != null ? cp.getAddress().getPincode() : null;
        if (StringUtils.hasText(pincode) && branchRepo.findByServiceablePincode(pincode).isEmpty()) {
            throw new ApiException(ErrorCode.NOT_SERVICEABLE, "Your pincode is not serviceable by any branch");
        }
    }

    @Transactional("postgresTransactionManager")
    public Long register(RegisterSendOtpRequest req) {
        var u = req.getUser(); var cp = req.getCustomerProfile();

        Address addr = Address.builder()
                .addressLine1(cp.getAddress().getAddressLine1())
                .addressLine2(cp.getAddress().getAddressLine2())
                .pincode(cp.getAddress().getPincode())
                .city(cp.getAddress().getCity())
                .state(cp.getAddress().getState())
                .build();
        addressRepo.save(addr);

        User user = User.builder()
                .firstName(u.getFirstName()).middleName(u.getMiddleName()).lastName(u.getLastName())
                .email(u.getEmail()).phone(u.getPhone())
                .passwordHashed(encoder.encode(u.getPassword()))
                .role(UserRole.customer).status(true).build();
        userRepo.save(user);

        CustomerProfile profile = CustomerProfile.builder()
                .user(user)
                .dateOfBirth(cp.getDateOfBirth())
                .pan(cp.getPan())
                .aadhar(cp.getAadhar())
                .address(addr).build();
        profileRepo.save(profile);

        return user.getUserId();
    }
}
