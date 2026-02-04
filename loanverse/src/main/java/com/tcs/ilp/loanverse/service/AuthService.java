package com.tcs.ilp.loanverse.service;


import com.tcs.ilp.loanverse.dto.auth.JwtLoginResponse;
import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.UserRepository;
import com.tcs.ilp.loanverse.security.JwtService;
import com.tcs.ilp.loanverse.util.Validators;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;



    @Transactional("postgresTransactionManager")
    public User verifyCredentialsOrThrow(String username, String password) {
        var user = (Validators.isEmail(username) ? userRepo.findByEmail(username) : userRepo.findByPhone(username))
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid credentials"));
        if (!Boolean.TRUE.equals(user.getStatus())) throw new ApiException(ErrorCode.UNAUTHORIZED, "Account disabled");
        if (!encoder.matches(password, user.getPasswordHashed()))
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid credentials");
        return user;
    }

    @Transactional("postgresTransactionManager")
    public JwtLoginResponse issueJwt(User user) {
        String token = jwt.generate(user.getUserId(), user.getRole().name());
        return JwtLoginResponse.builder().token(token).role(user.getRole().name()).build();
    }

    @Transactional("postgresTransactionManager")
    public User findAccountOrThrow(String username) {
        return (Validators.isEmail(username) ? userRepo.findByEmail(username) : userRepo.findByPhone(username))
                .orElseThrow(() -> new ApiException(ErrorCode.ACCOUNT_NOT_FOUND, "Account not found"));
    }
}

