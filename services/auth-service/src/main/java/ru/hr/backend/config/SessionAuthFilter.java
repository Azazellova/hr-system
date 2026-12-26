package ru.hr.backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.hr.backend.entity.AuthUser;
import ru.hr.backend.repository.AuthUserRepository;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class SessionAuthFilter extends OncePerRequestFilter {

    private final AuthUserRepository authUserRepository;

    public SessionAuthFilter(AuthUserRepository authUserRepository) {
        this.authUserRepository = authUserRepository;
    }


    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String employeeIdHeader = request.getHeader("X-Employee-Id");
        String sessionIdHeader = request.getHeader("X-Session-Id");

        if (employeeIdHeader == null || sessionIdHeader == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Необходимо авторизоваться"
            );
            return;
        }

        Long employeeId;
        UUID sessionId;

        try {
            employeeId = Long.parseLong(employeeIdHeader);
            sessionId = UUID.fromString(sessionIdHeader);
        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Некорректные данные сессии"
            );
            return;
        }

        AuthUser user = authUserRepository.findById(employeeId).orElse(null);

        if (user == null
                || user.getSessionId() == null
                || !user.getSessionId().equals(sessionId)) {

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Недействительная сессия"
            );
            return;
        }

        String role = user.getRoleId().equals(RoleConstants.HR)
                ? "ROLE_HR"
                : user.getRoleId().equals(RoleConstants.EMPLOYEE)
                ? "ROLE_EMPLOYEE"
                : user.getRoleId().equals(RoleConstants.ADMIN)
                ? "ROLE_ADMIN"
                : null;

        if (role == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Неизвестная роль пользователя");
            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        employeeId,
                        null,
                        List.of(new SimpleGrantedAuthority(role))
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();

        return path.equals("/auth/login")
                || path.startsWith("/swagger-ui/")
                || path.equals("/swagger-ui.html")
                || path.equals("/v3/api-docs")
                || path.equals("/auth/internal/accounts")
                || path.startsWith("/v3/api-docs/");
    }

}