package com.nidu.em.controller;

import com.nidu.em.dto.LoginRequest;
import com.nidu.em.dto.SignupRequest;
import com.nidu.em.model.User;
import com.nidu.em.security.JwtUtil;
import com.nidu.em.store.UserStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private UserStore userStore;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signup(@RequestBody SignupRequest req) {

        if (isBlank(req.getUsername()) || isBlank(req.getEmail()) || isBlank(req.getPassword())) {
            return error(HttpStatus.BAD_REQUEST, "Username, email and password are required.");
        }

        if (userStore.findByEmail(req.getEmail()).isPresent()) {
            return error(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User(
                UUID.randomUUID().toString(),
                req.getUsername(),
                req.getEmail().toLowerCase(),
                passwordEncoder.encode(req.getPassword())
        );
        userStore.save(user);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Account created successfully. Please log in."));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest req) {

        if (isBlank(req.getEmail()) || isBlank(req.getPassword())) {
            return error(HttpStatus.BAD_REQUEST, "Email and password are required.");
        }

        Optional<User> userOpt = userStore.findByEmail(req.getEmail());

        if (userOpt.isEmpty() || !passwordEncoder.matches(req.getPassword(), userOpt.get().getPassword())) {
            return error(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        User user = userOpt.get();
        String jwt = jwtUtil.generateToken(user.getId());

        Map<String, String> response = new HashMap<>();
        response.put("token", jwt);
        response.put("userId", user.getId());
        response.put("username", user.getUsername());

        return ResponseEntity.ok(response);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
