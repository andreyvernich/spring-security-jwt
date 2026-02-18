package org.example.springsecurityjwt.controller;

import lombok.AllArgsConstructor;
import org.example.springsecurityjwt.dto.AuthRequest;
import org.example.springsecurityjwt.dto.AuthResponse;
import org.example.springsecurityjwt.entity.User;
import org.example.springsecurityjwt.service.JWTUtils;
import org.example.springsecurityjwt.service.LoginAttemptService;
import org.example.springsecurityjwt.service.OurUserDetailedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;

@RestController
@AllArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JWTUtils jwtUtils;
    private final LoginAttemptService loginAttemptService;
    private final OurUserDetailedService userDetailsService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            if (userDetails instanceof User && !((User) userDetails).isAccountNonLocked()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account is locked");
            }

            loginAttemptService.loginSucceeded(userDetails.getUsername());

            String token = jwtUtils.generateToken(userDetails);
            String refreshToken = jwtUtils.generateRefreshToken(new HashMap<>(), userDetails);

            return ResponseEntity.ok(new AuthResponse(token, refreshToken));

        } catch (BadCredentialsException e) {
            loginAttemptService.loginFailed(request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }
}
