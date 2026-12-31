package app.security;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class VendorJwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;

    public VendorJwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }

        return List.of(
                "/api/vendor/auth/register",
                "/api/vendor/auth/verify-otp",
                "/api/vendor/auth/resend-otp",
                "/api/vendor/auth/login",
                "/api/vendor/auth/verify-login-otp",
                "/api/vendor/auth/google-login",
                "/api/vendor/auth/forgot-password",
                "/api/vendor/auth/reset-password"
        ).contains(path);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization == null ||
                !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7).trim();

        try {
            if (token.isEmpty() || !jwtTokenProvider.validateToken(token)) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid or expired access token");
                return;
            }

            String vendorId = jwtTokenProvider.getVendorIdFromToken(token);
            String role = jwtTokenProvider.getRoleFromToken(token);

            if (vendorId == null || vendorId.isBlank() ||
                    !"VENDOR".equals(role)) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Invalid vendor access token");
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            vendorId,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_VENDOR"))
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (RuntimeException exception) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Unable to authenticate access token");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
