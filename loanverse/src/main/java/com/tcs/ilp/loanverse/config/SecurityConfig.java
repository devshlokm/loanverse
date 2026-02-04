////package com.tcs.ilp.loanverse.config;
////
////import com.tcs.ilp.loanverse.security.JwtAuthFilter;
////import lombok.RequiredArgsConstructor;
////import org.springframework.beans.factory.annotation.Autowired;
////import org.springframework.context.annotation.*;
////import org.springframework.security.authentication.AuthenticationManager;
////import org.springframework.security.config.annotation.authentication.configuration.*;
////import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////import org.springframework.security.config.http.*;
////import org.springframework.security.crypto.bcrypt.*;
////import org.springframework.security.crypto.password.PasswordEncoder;
////import org.springframework.security.web.*;
////
////@Configuration
////@EnableMethodSecurity
////@RequiredArgsConstructor
////public class SecurityConfig {
////
////    private final JwtAuthFilter jwtAuthFilter;
////
////    @Bean
////    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
////        http.csrf(csrf -> csrf.disable())
////                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
////
////                .authorizeHttpRequests(auth -> auth
////                        .requestMatchers("/get-captcha").permitAll()
////                        .requestMatchers("/cust/**").permitAll()
////                        .requestMatchers("/bank/**").permitAll()
////                        .requestMatchers("/admin/**").hasRole("ADMIN")
////                        .anyRequest().authenticated()
////                )
////
////                .addFilterBefore(jwtAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
////        return http.build();
////    }
////
////    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
////
////    @Bean
////    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
////        return config.getAuthenticationManager();
////    }
////}
//
//
//package com.tcs.ilp.loanverse.config;
//
//import com.tcs.ilp.loanverse.security.JwtAuthFilter;
//import com.tcs.ilp.loanverse.security.filter.RequestLoggingFilter;
//import com.tcs.ilp.loanverse.security.filter.ResetPasswordEnforcementFilter;
//import lombok.RequiredArgsConstructor;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.context.annotation.*;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.config.annotation.authentication.configuration.*;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.http.*;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.*;
//
//@Configuration
//@EnableMethodSecurity
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private final JwtAuthFilter jwtAuthFilter;
//    private final ResetPasswordEnforcementFilter resetPasswordEnforcementFilter;
//    private final RequestLoggingFilter requestLoggingFilter;
//
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http.csrf(csrf -> csrf.disable())
//                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers("/get-captcha").permitAll()
//                        .requestMatchers("/cust/register/**").permitAll()
//                        .requestMatchers("/cust/sign-in/**").permitAll()
//                        .requestMatchers("/cust/forget-password-**").permitAll()
//                        .requestMatchers("/bank/sign-in-**").permitAll()
//
//                        // Reset password endpoint MUST be authenticated (JWT)
//                        .requestMatchers("/cust/reset-password").authenticated()
//
//                        // Admin endpoints protected with RBAC
//                        .requestMatchers("/admin/**").hasRole("ADMIN")
//
//                        .anyRequest().authenticated()
//                );
//
//        // Order: JWT -> Reset-Password Enforcement -> Logging
//        http.addFilterBefore(jwtAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
//        http.addFilterAfter(resetPasswordEnforcementFilter, JwtAuthFilter.class);
//        http.addFilterAfter(requestLoggingFilter, ResetPasswordEnforcementFilter.class);
//
//        return http.build();
//    }
//
//    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//        return config.getAuthenticationManager();
//    }
//}


package com.tcs.ilp.loanverse.config;

import com.tcs.ilp.loanverse.security.JwtAuthFilter;
import com.tcs.ilp.loanverse.security.filter.RequestLoggingFilter;
import com.tcs.ilp.loanverse.security.filter.ResetPasswordEnforcementFilter;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ResetPasswordEnforcementFilter resetPasswordEnforcementFilter;
    private final RequestLoggingFilter requestLoggingFilter;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/get-captcha").permitAll()
                        .requestMatchers("/cust/register/**").permitAll()
                        .requestMatchers("/cust/sign-in/**").permitAll()
                        .requestMatchers("/cust/forget-password-**").permitAll()
                        .requestMatchers("/bank/sign-in-**").permitAll()
                        .requestMatchers("/branches/**").permitAll()

                        // Reset password endpoint MUST be authenticated (JWT)
                        .requestMatchers("/cust/reset-password").authenticated()

                        // Admin endpoints protected with RBAC
                        .requestMatchers("/admin/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                );

        // Order: JWT -> Reset-Password Enforcement -> Logging
        http.addFilterBefore(jwtAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
        http.addFilterAfter(resetPasswordEnforcementFilter, JwtAuthFilter.class);
        http.addFilterAfter(requestLoggingFilter, ResetPasswordEnforcementFilter.class);

        return http.build();
    }

    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}