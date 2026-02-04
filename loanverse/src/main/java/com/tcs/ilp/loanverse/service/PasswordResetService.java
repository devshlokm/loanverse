package com.tcs.ilp.loanverse.service;


import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class PasswordResetService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;



    @Transactional("postgresTransactionManager")
    public void resetPassword(User user, String newPassword) {
        if (newPassword == null || newPassword.length() < 8)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Password too short");
        user.setPasswordHashed(encoder.encode(newPassword));
        user.setResetPassword(Boolean.FALSE);
        userRepo.save(user);
    }
}
