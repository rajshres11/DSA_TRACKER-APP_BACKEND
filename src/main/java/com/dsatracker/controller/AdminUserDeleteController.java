package com.dsatracker.controller;

import com.dsatracker.entity.Role;
import com.dsatracker.entity.User;
import com.dsatracker.repository.ProgressRepository;
import com.dsatracker.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserDeleteController {

    private final UserRepository users;
    private final ProgressRepository progress;

    public AdminUserDeleteController(
            UserRepository users,
            ProgressRepository progress) {
        this.users = users;
        this.progress = progress;
    }

    @DeleteMapping("/{userId}")
    @Transactional
    public ResponseEntity<Void> deleteUser(
            @PathVariable("userId") Long userId,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Sign in first");
        }

        // Verify the caller's current role from the backend database.
        User caller = users.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Account not found"));

        if (caller.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only admins can delete users");
        }

        User target = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // Protect admin accounts, including the current admin.
        if (target.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin accounts cannot be deleted");
        }

        // Remove progress and saved Java/C++ answers before the user.
        progress.deleteAll(progress.findByUserUserId(userId));
        progress.flush();

        users.delete(target);
        users.flush();

        return ResponseEntity.noContent().build();
    }
}
