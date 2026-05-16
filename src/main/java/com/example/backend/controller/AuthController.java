// src/main/java/com/example/backend/controller/AuthController.java
package com.example.backend.controller;

import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.SignupRequest;
import com.example.backend.dto.response.MessageResponse;
import com.example.backend.dto.response.UserProfileDto;
import com.example.backend.security.services.UserDetailsImpl;
import com.example.backend.service.AuthService;
import com.example.backend.service.VerificationTokenService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5174", maxAge = 3600)
public class AuthController {

    private final AuthService authService;
    private final VerificationTokenService tokenService;

    @Autowired
    public AuthController(AuthService authService,
                          VerificationTokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/signin")
    public ResponseEntity<MessageResponse> authenticateUser(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletResponse response
    ) {
        var jwt = authService.authenticateUser(loginRequest).getToken();

        ResponseCookie cookie = ResponseCookie.from("AUTH_TOKEN", jwt)
                .httpOnly(true)
                .secure(false)          // false for local HTTP
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(new MessageResponse("Signed in successfully"));
    }

    @PostMapping("/signout")
    public ResponseEntity<MessageResponse> logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("AUTH_TOKEN", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Lax")
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(new MessageResponse("Signed out successfully"));
    }

    @PostMapping("/signup")
    public ResponseEntity<MessageResponse> registerUser(
            @Valid @RequestBody SignupRequest signUpRequest
    ) {
        var msg = authService.registerUser(signUpRequest);
        return ResponseEntity.ok(msg);
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileDto> getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            return ResponseEntity.badRequest().build();
        }

        var user = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        var dto = new UserProfileDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhotoUrl(),
                roles
        );
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<MessageResponse> verifyEmail(@RequestParam String token) {
        boolean ok = tokenService.verifyToken(token);
        if (!ok) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Invalid or expired verification token"));
        }
        return ResponseEntity.ok(new MessageResponse("Email verified successfully"));
    }
}
