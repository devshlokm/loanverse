
package com.tcs.ilp.loanverse.security.filter;

import com.tcs.ilp.loanverse.entity.LogEntry;
import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.repo.LogRepository;
import com.tcs.ilp.loanverse.repo.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
//import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    private final LogRepository logRepository;
    private final UserRepository userRepository;


    @Override
//    @Transactional("postgresTransactionManager")
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        long start = System.currentTimeMillis();
        try {
            chain.doFilter(req, res);
        } finally {
            int status = res.getStatus();
            String method = req.getMethod();
            String path = req.getRequestURI();

            // Determine caller user
            Long userId = 1L; // default for public routes
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() != null) {
                try {
                    userId = Long.valueOf(auth.getPrincipal().toString());
                } catch (NumberFormatException ignore) { /* keep default 1 */ }
            }

            Long finalUserId = userId;
            User user = userRepository.findById(userId).orElseGet(() -> {
                // Create a minimal surrogate if userId=1 is not in DB.
                // Alternatively, you can skip linking user when it's 1.
                User u = new User();
                u.setUserId(finalUserId);
                return u;
            });

            String action = "%s %s -> %d (%d ms)".formatted(method, path, status, (System.currentTimeMillis() - start));

            LogEntry entry = LogEntry.builder()
                    .user(userId == null ? null : user)
                    .action(action)
                    .timeStamp(OffsetDateTime.now())
                    .build();
            logRepository.save(entry);
        }
    }
}
