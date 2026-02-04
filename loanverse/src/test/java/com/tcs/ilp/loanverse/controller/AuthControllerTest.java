
// src/test/java/com/tcs/ilp/loanverse/controller/AuthControllerTest.java
package com.tcs.ilp.loanverse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcs.ilp.loanverse.dto.auth.*;
import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.entity.enums.UserRole;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.UserRepository;
import com.tcs.ilp.loanverse.security.JwtService;
import com.tcs.ilp.loanverse.service.*;
import com.tcs.ilp.loanverse.testutil.MockMvcBase;
import org.junit.jupiter.api.*;
import org.mockito.*;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest extends MockMvcBase {

    @InjectMocks AuthController controller;

    @Mock CaptchaService captchaService;
    @Mock OtpService otpService;
    @Mock RegistrationService registrationService;
    @Mock AuthService authService;
    @Mock PasswordResetService passwordResetService;
    @Mock UserRepository userRepository;
    @Mock JwtService jwtService;

    ObjectMapper om = new ObjectMapper();

    @BeforeEach
    void setUp() {
        init(controller);
    }

    @Test
    void getCaptcha_success() throws Exception {
        var req = new GetCaptchaRequest();
        req.setSessionId("sess1");
        var resp = CaptchaResponse.builder().captchaId("sess1").imageBase64("abc").build();
        when(captchaService.generate(any())).thenReturn(resp);

        mockMvc.perform(post("/get-captcha")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.captchaId", is("sess1")));

        verify(captchaService).generate(any());
    }

    @Test
    void registerSendOtp_success() throws Exception {
        var dto = new RegisterSendOtpRequest();
        dto.setSessionId("s1"); dto.setCaptchaValue("ABC123");
        var u = new RegisterSendOtpRequest.UserDto();
        u.setFirstName("A"); u.setLastName("B"); u.setEmail("a@b.com"); u.setPhone("9999999999"); u.setPassword("Passw0rd!");
        dto.setUser(u);
        var cp = new RegisterSendOtpRequest.CustomerProfileDto();
        cp.setPan("ABCDE1234F"); cp.setAadhar("123456789012");
        var ad = new RegisterSendOtpRequest.AddressDto();
        ad.setAddressLine1("L1"); ad.setPincode("695001"); ad.setCity("TVM"); ad.setState("KL");
        cp.setAddress(ad);
        dto.setCustomerProfile(cp);

        doNothing().when(captchaService).verify("s1","ABC123");
        doNothing().when(registrationService).verifyRegistration(any());
        doNothing().when(otpService).sendOtp(eq("s1"), eq("a@b.com"), eq("register"), eq("email"));
        doNothing().when(otpService).sendOtp(eq("s1"), eq("9999999999"), eq("register"), eq("sms"));

        mockMvc.perform(post("/cust/register/send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        verify(captchaService).verify("s1","ABC123");
        verify(registrationService).verifyRegistration(any());
        verify(otpService, times(2)).sendOtp(any(), any(), any(), any());
    }

    @Test
    void signInVerify_success_issueJwt() throws Exception {
        var req = new SignInVerifyOtpRequest();
        req.setSessionId("s1"); req.setCaptchaValue("cv");
        req.setUsername("a@b.com"); req.setPassword("Passw0rd!"); req.setOtp("123456");

        var user = User.builder().userId(42L).role(UserRole.customer).status(true).build();

        doNothing().when(captchaService).verify("s1", "cv");
        doNothing().when(otpService).verifyOtpOrThrow("s1","a@b.com","login","123456");
        when(authService.verifyCredentialsOrThrow("a@b.com","Passw0rd!")).thenReturn(user);
        when(authService.issueJwt(user)).thenReturn(JwtLoginResponse.builder().token("tkn").role("customer").build());

        mockMvc.perform(post("/cust/sign-in/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.token", is("tkn")))
                .andExpect(jsonPath("$.data.role", is("customer")));

        verify(otpService).verifyOtpOrThrow("s1","a@b.com","login","123456");
    }

    @Test
    void forgotPwdSendOtp_invalidCaptcha() throws Exception {
        var req = new ForgotPwdSendOtpRequest();
        req.setSessionId("s1"); req.setCaptchaValue("bad"); req.setUsername("a@b.com");

        doThrow(new ApiException(ErrorCode.INVALID_CAPTCHA, "Invalid captcha"))
                .when(captchaService).verify("s1","bad");

        mockMvc.perform(post("/cust/forget-password-send-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.error.code", is("INVALID_CAPTCHA")));
    }

    @Test
    void bankResetPassword_success() throws Exception {
        // Auth required; simulate SecurityContext with userId=99
        com.tcs.ilp.loanverse.testutil.TestSecurityUtils.setAuth(99L, "MANAGEMENT");

        when(userRepository.findById(99L)).thenReturn(java.util.Optional.of(User.builder().userId(99L).build()));

        mockMvc.perform(post("/bank/reset-password")
                        .header("Authorization","Bearer abc.def.ghi")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"Passw0rd!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)));

        verify(userRepository).findById(99L);
        verify(passwordResetService).resetPassword(any(), eq("Passw0rd!"));
    }
}
