package az.fitnest.reservationbackend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class FitnestSecurityFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // 🔥 IMPORTANT: bypass auth endpoints
        if (path.startsWith("/api/auth")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger")
                || path.startsWith("/actuator")) {

            filterChain.doFilter(request, response);
            return;
        }

        String userIdStr = request.getHeader("X-User-Id");

        if (userIdStr != null && !userIdStr.isBlank()) {
            try {
                Long userId = Long.parseLong(userIdStr);

                String rolesHeader = request.getHeader("X-User-Roles");
                String scopes = request.getHeader("X-Scopes");

                List<String> roles = new ArrayList<>();

                String source = (rolesHeader != null && !rolesHeader.isBlank())
                        ? rolesHeader
                        : scopes;

                if (source != null && !source.isBlank()) {
                    roles = Arrays.stream(source.split("[,\\s]+"))
                            .map(String::trim)
                            .filter(r -> !r.isEmpty())
                            .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                            .collect(Collectors.toList());
                } else {
                    roles.add("ROLE_USER");
                }

                authenticate(userId, roles);

            } catch (Exception ignored) {
            }
        }

        filterChain.doFilter(request, response);
    }

    private void authenticate(Object principal, List<String> roles) {

        List<SimpleGrantedAuthority> authorities = roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, authorities);

        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}