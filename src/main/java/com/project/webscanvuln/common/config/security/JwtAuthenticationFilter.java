package com.project.webscanvuln.common.config.security;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private JwtUtil jwtUtil;
    private CustomUserdetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserdetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)throws IOException, ServletException {
        try {
            String accessToken = extractTokenFromRequest(request);

            if (accessToken != null && jwtUtil.validateAccessToken(accessToken)) {
                Claims claims = jwtUtil.getClaimsFromAccessToken(accessToken);
                authenticateFromClaims(claims, request);
            } else if (accessToken != null && jwtUtil.isAccessTokenExpired(accessToken)) {
                logger.warn("Access token is expired, trying refresh token");

                String refreshToken = extractRefreshTokenFromRequest(request);
                if (refreshToken != null && jwtUtil.validateRefreshToken(refreshToken)) {
                    Claims refreshClaims = jwtUtil.getClaimsFromRefreshToken(refreshToken);
                    CustomUserDetails userDetails = authenticateFromClaims(refreshClaims, request);

                    if (userDetails != null) {
                        String newAccessToken = jwtUtil.generateAccessToken(userDetails);
                        // Return a new access token so client can retry without forcing login.
                        response.setHeader("X-New-Access-Token", newAccessToken);
                        response.setHeader("Authorization", "Bearer " + newAccessToken);
                    }
                } else {
                    logger.warn("Refresh token is invalid or expired");
                }
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e);
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private String extractRefreshTokenFromRequest(HttpServletRequest request) {
        String refreshHeader = request.getHeader("Refresh-Token");
        if (refreshHeader != null && !refreshHeader.isBlank()) {
            return refreshHeader;
        }

        String refreshHeaderAlt = request.getHeader("X-Refresh-Token");
        if (refreshHeaderAlt != null && !refreshHeaderAlt.isBlank()) {
            return refreshHeaderAlt;
        }

        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    private CustomUserDetails authenticateFromClaims(Claims claims, HttpServletRequest request) {
        if (claims == null) {
            return null;
        }

        String userId = claims.getSubject();
        if (userId == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            return null;
        }

        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserById(userId);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return userDetails;
    }
    
}
