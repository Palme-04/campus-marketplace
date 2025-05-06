package at.ac.tuwien.sepr.groupphase.backend.security;

import at.ac.tuwien.sepr.groupphase.backend.config.properties.SecurityProperties;
import at.ac.tuwien.sepr.groupphase.backend.entity.ApplicationUser;
import at.ac.tuwien.sepr.groupphase.backend.repository.AccountJdbcDao;
import at.ac.tuwien.sepr.groupphase.backend.repository.impl.AccountJdbcDaoImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

@Service
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final SecurityProperties securityProperties;
    private final AccountJdbcDao accountJdbcDao;

    public JwtAuthorizationFilter(SecurityProperties securityProperties, AccountJdbcDao accountJdbcDao) {
        this.securityProperties = securityProperties;
        this.accountJdbcDao = accountJdbcDao;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws IOException, ServletException {
        String token = request.getHeader("Authorization");

        if (token == null || token.isBlank()) {
            chain.doFilter(request, response);
            return;
        }

        try {
            UsernamePasswordAuthenticationToken authToken = getAuthToken(token);
            if (authToken != null) {
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (IllegalArgumentException | JwtException e) {
            LOGGER.debug("Invalid authorization attempt: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // Change to 401 if token is invalid
            response.getWriter().write("Invalid authorization header or token");
            return;
        }

        chain.doFilter(request, response);
    }

    private UsernamePasswordAuthenticationToken getAuthToken(String token)
        throws JwtException, IllegalArgumentException {

        if (!token.startsWith(securityProperties.getAuthTokenPrefix())) {
            throw new IllegalArgumentException("Authorization header is malformed or missing 'Bearer'");
        }

        byte[] signingKey = securityProperties.getJwtSecret().getBytes();

        Claims claims = Jwts.parser()
            .verifyWith(Keys.hmacShaKeyFor(signingKey))
            .build()
            .parseSignedClaims(token.replace(securityProperties.getAuthTokenPrefix(), ""))
            .getPayload();

        String email = claims.getSubject();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Token contains no user");
        }

        final List<SimpleGrantedAuthority> authorities = ((List<?>) claims.get("rol"))
            .stream()
            .map(role -> new SimpleGrantedAuthority((String) role))
            .toList();

        MDC.put("u", email);

        ApplicationUser applicationUser = accountJdbcDao.findByEmail(email);

        if (applicationUser == null) {
            throw new IllegalArgumentException("User not found: " + email);
        }
        LOGGER.info("JWT token valid. Authenticated user: '{}' (ID: {})", applicationUser.getEmail(), applicationUser.getId());

        return new UsernamePasswordAuthenticationToken(applicationUser, null, authorities);
    }

}
