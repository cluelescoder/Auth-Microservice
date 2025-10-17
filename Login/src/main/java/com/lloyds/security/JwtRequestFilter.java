package com.lloyds.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private CustomerDetails customerDetails;
    private static final String TOKEN_ERROR = "Invalid JWT token";
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        log.info("Processing request: {}", requestURI);

        if (requestURI.equals("/auth/login")||requestURI.equals("/auth/verify")||requestURI.equals("/auth/resendOtp")|| requestURI.equals("/auth/forgetpassword/reset-password")||requestURI.equals("/auth/forgetpassword/confirm") || requestURI.equals("/auth/forgetpassword/email")  || requestURI.equals("/auth/dummylogin") ) {
            log.info("Skipping JWT validation for endpoint: {}", requestURI);
            chain.doFilter(request, response);
            return;
        }

        final String authorizationHeader = request.getHeader("Authorization");
        String customerId = null;
        String jwt = null;

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            log.info("Extracted JWT token from Authorization header.");
            try {
                customerId = jwtUtil.extractId(jwt);
                log.info("Extracted Customer ID from JWT: {}", customerId);
            } catch (Exception e) {
                log.error("Failed to extract Customer ID from JWT: {}", e.getMessage(), e);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, TOKEN_ERROR);
                return;
            }
        } else {
            log.error("Authorization header is missing or does not start with 'Bearer '. Request rejected.");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authorization header missing or invalid");
            return;
        }

        if (customerId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            log.info("Customer ID is not null and authentication context is empty. Validating token.");

            UserDetails userDetails = null;
            try {
                userDetails = customerDetails.loadUserByUsername(customerId);
            } catch (Exception e) {
                log.error("Failed to load user details for Customer ID {}: {}", customerId, e.getMessage(), e);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User details not found");
                return;
            }

            if (jwtUtil.extractId(jwt).equals(customerId)) {
                log.info("JWT token is valid for Customer ID: {}", customerId);

                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()); // Authorities can be added if needed
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.info("Authentication context successfully updated for Customer ID: {}", customerId);
            } else {
                log.error("JWT token validation failed for Customer ID: {}", customerId);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, TOKEN_ERROR);
                return;
            }
        } else if (customerId == null) {
            log.error("Customer ID extracted from JWT is null. Request rejected.");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, TOKEN_ERROR);
            return;
        }

        log.info("Proceeding with the filter chain.");
        chain.doFilter(request, response);
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.startsWith("/actuator");
    }
}
