package org.example.springsecurityjwt.service;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.springsecurityjwt.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 5;
    private final UserRepository userRepository;

    @Transactional
    public void loginSucceeded(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setFailedAttempts(0);
            userRepository.save(user);
        });
    }

    @Transactional
    public void loginFailed(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            int attempts = user.getFailedAttempts() + 1;
            if (attempts >= MAX_ATTEMPTS) {
                user.setAccountNonLocked(false);
                user.setFailedAttempts(0);
                log.warn("Account {} locked due to {} failed attempts", username, MAX_ATTEMPTS);
            } else {
                user.setFailedAttempts(attempts);
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public void unlockAccount(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setAccountNonLocked(true);
            user.setFailedAttempts(0);
            userRepository.save(user);
            log.info("Account {} unlocked by admin", username);
        });
    }
}
