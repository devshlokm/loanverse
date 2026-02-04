package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.auth.*;
import com.tcs.ilp.loanverse.entity.enums.UserRole;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.service.*;
// import com.tcs.ilp.loanverse.util.SecurityUtils;
import com.tcs.ilp.loanverse.util.Validators;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import com.tcs.ilp.loanverse.repo.UserRepository;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final CaptchaService captchaService;
    private final OtpService otpService;
    private final RegistrationService registrationService;
    private final AuthService authService;
    private final PasswordResetService passwordResetService;
    private final UserRepository userRepository;


    @GetMapping("/")
    public String chk(){
        return "Success";
    }


    // ---------- CAPTCHA ----------
    @GetMapping("/get-captcha")
    public ResponseEntity<ApiResponse<CaptchaResponse>> getCaptcha(HttpServletRequest http) {
        var resp = captchaService.generate(http.getSession(false) == null ? http.getSession().getId(): http.getSession(false).getId());
        return ResponseEntity.ok(ApiResponse.ok(resp, "Captcha generated"));
    }

    // ---------- CUSTOMER REGISTER: SEND OTP (email + phone) ----------
    @PostMapping("/cust/register/send-otp")
    public ResponseEntity<ApiResponse<Void>> registerSendOtp(@Valid @RequestBody RegisterSendOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());

        registrationService.verifyRegistration(req); // unique checks

        // Send OTPs for both channels
        otpService.sendOtp(req.getSessionId(), req.getUser().getEmail(), "register", "email");
        otpService.sendOtp(req.getSessionId(), req.getUser().getPhone(), "register", "sms");

        log.info("Register send-otp success for email={} phone={}",
                com.tcs.ilp.loanverse.util.Masking.maskEmail(req.getUser().getEmail()),
                com.tcs.ilp.loanverse.util.Masking.maskPhone(req.getUser().getPhone()));

        return ResponseEntity.ok(ApiResponse.ok(null, "OTP sent successfully"));
    }

    // ---------- CUSTOMER REGISTER: VERIFY OTP (emailOtp + phoneOtp) + REGISTER ----------
    @PostMapping("/cust/register/verify-otp")
    public ResponseEntity<ApiResponse<Void>> registerVerify(@Valid @RequestBody RegisterVerifyOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());

        // verify both OTPs
        otpService.verifyOtpOrThrow(req.getSessionId(), req.getUser().getEmail(), "register", req.getEmailOtp());
        otpService.verifyOtpOrThrow(req.getSessionId(), req.getUser().getPhone(), "register", req.getPhoneOtp());

        // verify again (defense)
        var rsor = new RegisterSendOtpRequest();
        rsor.setSessionId(req.getSessionId());
        rsor.setCaptchaValue(req.getCaptchaValue()); // not needed now
        rsor.setUser(req.getUser());
        rsor.setCustomerProfile(req.getCustomerProfile());
        registrationService.verifyRegistration(rsor);

        registrationService.register(rsor);

        log.info("Registration successful for email={} phone={}",
                com.tcs.ilp.loanverse.util.Masking.maskEmail(req.getUser().getEmail()),
                com.tcs.ilp.loanverse.util.Masking.maskPhone(req.getUser().getPhone()));

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(null, "Registration successful"));
    }

    // ---------- CUSTOMER FORGOT PASSWORD: SEND OTP ----------
    @PostMapping("/cust/forget-password-send-otp")
    public ResponseEntity<ApiResponse<Void>> forgotPwdSendOtp(@Valid @RequestBody ForgotPwdSendOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        // var user = authService.findAccountOrThrow(req.getUsername());
        var channel = Validators.isEmail(req.getUsername()) ? "email" : "sms";
        otpService.sendOtp(req.getSessionId(), req.getUsername(), "reset_password", channel);

        log.info("Forgot password OTP sent for {}", Validators.isEmail(req.getUsername())
                ? com.tcs.ilp.loanverse.util.Masking.maskEmail(req.getUsername())
                : com.tcs.ilp.loanverse.util.Masking.maskPhone(req.getUsername()));
        return ResponseEntity.ok(ApiResponse.ok(null, "OTP sent"));
    }

    // ---------- CUSTOMER FORGOT PASSWORD: VERIFY OTP + RESET ----------
    @PostMapping("/cust/forget-password-verify-otp")
    public ResponseEntity<ApiResponse<Void>> forgotPwdVerify(@Valid @RequestBody ForgotPwdVerifyOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        otpService.verifyOtpOrThrow(req.getSessionId(), req.getUsername(), "reset_password", req.getOtp());
        var user = authService.findAccountOrThrow(req.getUsername());
        passwordResetService.resetPassword(user, req.getPassword());

        log.info("Password reset successful for {}", Validators.isEmail(req.getUsername())
                ? com.tcs.ilp.loanverse.util.Masking.maskEmail(req.getUsername())
                : com.tcs.ilp.loanverse.util.Masking.maskPhone(req.getUsername()));
        return ResponseEntity.ok(ApiResponse.ok(null, "Password reset successful"));
    }

    // ---------- CUSTOMER SIGN-IN: SEND OTP ----------
    @PostMapping("/cust/sign-in/send-otp")
    public ResponseEntity<ApiResponse<Void>> signInSendOtp(@Valid @RequestBody SignInSendOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        var user = authService.verifyCredentialsOrThrow(req.getUsername(), req.getPassword()); // bcrypt check
        var channel = Validators.isEmail(req.getUsername()) ? "email" : "sms";
        otpService.sendOtp(req.getSessionId(), req.getUsername(), "login", channel);

        log.info("Sign-in OTP sent for userId={} channel={}", user.getUserId(), channel);
        return ResponseEntity.ok(ApiResponse.ok(null, "OTP sent"));
    }

    // ---------- CUSTOMER SIGN-IN: VERIFY OTP + LOGIN ----------
    @PostMapping("/cust/sign-in/verify-otp")
    public ResponseEntity<ApiResponse<JwtLoginResponse>> signInVerify(@Valid @RequestBody SignInVerifyOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        otpService.verifyOtpOrThrow(req.getSessionId(), req.getUsername(), "login", req.getOtp());
        var user = authService.verifyCredentialsOrThrow(req.getUsername(), req.getPassword());
        var jwt = authService.issueJwt(user);

        log.info("Login successful for userId={} role={}", user.getUserId(), user.getRole().name());
        return ResponseEntity.ok(ApiResponse.ok(jwt, "Login successful"));
    }

    // ---------- BANK SIGN-IN: SEND OTP (role != customer) ----------
    @PostMapping("/bank/sign-in-send-otp")
    public ResponseEntity<ApiResponse<Void>> bankSignInSendOtp(@Valid @RequestBody SignInSendOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        var user = authService.verifyCredentialsOrThrow(req.getUsername(), req.getPassword());
        if (user.getRole() == UserRole.customer)
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Not a bank user");
        var channel = Validators.isEmail(req.getUsername()) ? "email" : "sms";
        otpService.sendOtp(req.getSessionId(), req.getUsername(), "bank_login", channel);

        log.info("Bank sign-in OTP sent for userId={} role={}", user.getUserId(), user.getRole().name());
        return ResponseEntity.ok(ApiResponse.ok(null, "OTP sent"));
    }

    // ---------- BANK SIGN-IN: VERIFY OTP + LOGIN ----------
    @PostMapping("/bank/sign-in-verify-otp")
    public ResponseEntity<ApiResponse<JwtLoginResponse>> bankSignInVerify(@Valid @RequestBody SignInVerifyOtpRequest req, HttpServletRequest http) {
        req.setSessionId(http.getSession(false).getId());
        captchaService.verify(req.getSessionId(), req.getCaptchaValue());
        otpService.verifyOtpOrThrow(req.getSessionId(), req.getUsername(), "bank_login", req.getOtp());
        var user = authService.verifyCredentialsOrThrow(req.getUsername(), req.getPassword());
        if (user.getRole() == UserRole.customer)
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Not a bank user");
        var jwt = authService.issueJwt(user);

        log.info("Bank login successful for userId={} role={}", user.getUserId(), user.getRole().name());
        return ResponseEntity.ok(ApiResponse.ok(jwt, "Login successful"));
    }

    // ---------- BANK SIGN-IN (RESET-PWD) VERIFY OTP + LOGIN (same semantics) ----------

    @PostMapping("/bank/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPasswordJwt(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {

        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.length() < 8) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Password too short");
        }

        // Extract userId from SecurityContext (JwtAuthFilter sets principal = userId)
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        Long userId;
        try {
            userId = Long.valueOf(auth.getPrincipal().toString());
        } catch (NumberFormatException e) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }

        // var user = SecurityUtils.currentUserIdOrThrow();
        // ^ NOTE: Better: fetch via UserRepository directly here for userId. For clarity, do it inline:



        var u = userRepository.findById(userId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        passwordResetService.resetPassword(u, newPassword); // will also turn off resetPassword

        return ResponseEntity.ok(ApiResponse.ok(null, "Password reset successful"));
    }

}
