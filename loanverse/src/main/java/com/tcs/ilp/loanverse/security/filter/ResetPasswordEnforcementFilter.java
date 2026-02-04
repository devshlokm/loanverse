
package com.tcs.ilp.loanverse.security.filter;

import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.UserRepository;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class ResetPasswordEnforcementFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    // Endpoints allowed even if resetPassword=true (must be authenticated with JWT)
    private static final Set<String> ALLOWED_PATHS = Set.of(
// secured reset API
            "/bank/reset-password"
            // add others if needed
    );



    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String path = req.getRequestURI();

        // Only enforce for authenticated requests (authorized endpoints).
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() != null) {
            String userIdStr = String.valueOf(auth.getPrincipal());
            try {
                Long userId = Long.valueOf(userIdStr);
                User user = userRepository.findById(userId).orElse(null);
                if (user != null && Boolean.TRUE.equals(user.getResetPassword())) {
                    // If not calling an allowed reset endpoint, block
                    if (!ALLOWED_PATHS.contains(path)) {
                        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        String body = """
                            {"success":false,"error":{"code":"%s","message":"Password reset required. Please reset your password to continue."}}
                            """.formatted(ErrorCode.RESET_PASSWORD_REQUIRED.name());
                        res.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
                        return;
                    }
                }
            } catch (NumberFormatException ignore) {
                // If principal is not numeric userId, let the request flow; controllers likely block anyway
            }
        }

        chain.doFilter(req, res);
    }
}
