package org.example.springsecurityjwt.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {
    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'SUPER_ADMIN')")
    public String profile() {
        return "Profile info - доступно для всех аутентифицированных";
    }

    @PostMapping("/moderate")
    @PreAuthorize("hasAnyRole('MODERATOR', 'SUPER_ADMIN')")
    public String moderate() {
        return "Moderation done - доступно модераторам и админу";
    }

    @DeleteMapping("/admin/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public String deleteUser(@PathVariable Long id) {
        return "User " + id + " deleted - только SUPER_ADMIN";
    }
}
