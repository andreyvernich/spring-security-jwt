package org.example.springsecurityjwt.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class ExceptionHandlerFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            log.error("Exception in filter chain: ", ex);
            handleException(response, ex, request);
        }
    }

    private void handleException(HttpServletResponse response, Exception ex, HttpServletRequest request) throws IOException {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "An unexpected error occurred";

        if (ex instanceof io.jsonwebtoken.ExpiredJwtException) {
            status = HttpStatus.UNAUTHORIZED;
            message = "JWT token has expired";
        } else if (ex instanceof io.jsonwebtoken.SignatureException ||
                ex instanceof io.jsonwebtoken.MalformedJwtException ||
                ex instanceof io.jsonwebtoken.UnsupportedJwtException ||
                ex instanceof IllegalArgumentException) {
            status = HttpStatus.UNAUTHORIZED;
            message = "Invalid JWT token";
        } else if (ex instanceof org.springframework.security.authentication.BadCredentialsException) {
            status = HttpStatus.UNAUTHORIZED;
            message = "Invalid username or password";
        }

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> errorBody = new HashMap<>();
        errorBody.put("timestamp", LocalDateTime.now().toString());
        errorBody.put("status", status.value());
        errorBody.put("error", status.getReasonPhrase());
        errorBody.put("message", message);
        errorBody.put("path", request.getRequestURI());

        response.getWriter().write(new ObjectMapper().writeValueAsString(errorBody));
    }
}
