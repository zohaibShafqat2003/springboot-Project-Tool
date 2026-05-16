package com.example.backend.service.impl;

import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.SignupRequest;
import com.example.backend.dto.response.JwtResponse;
import com.example.backend.dto.response.MessageResponse;
import com.example.backend.model.AuthProvider;
import com.example.backend.model.ERole;
import com.example.backend.model.Role;
import com.example.backend.model.User;
import com.example.backend.repository.RoleRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.security.jwt.JwtUtils;
import com.example.backend.security.services.UserDetailsImpl;
import com.example.backend.service.AuthService;
import com.example.backend.service.EmailService;
import com.example.backend.service.VerificationTokenService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;
    private final EmailService emailService;
    private final VerificationTokenService tokenService;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder encoder,
            JwtUtils jwtUtils,
            EmailService emailService,
            VerificationTokenService tokenService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository        = userRepository;
        this.roleRepository        = roleRepository;
        this.encoder               = encoder;
        this.jwtUtils              = jwtUtils;
        this.emailService          = emailService;
        this.tokenService          = tokenService;
    }

    @Override
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        String token = jwtUtils.generateJwtToken(auth);
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList());

        return new JwtResponse(
                token,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles,
                userDetails.getFullName(),
                userDetails.getPhotoUrl()
        );
    }

    @Override
    public MessageResponse registerUser(SignupRequest signUpRequest) {
        if (!signUpRequest.getPassword().equals(signUpRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirmPassword do not match");
        }

        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            throw new IllegalArgumentException("Error: Username is already taken!");
        }
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new IllegalArgumentException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setFullName(signUpRequest.getFullName());
        user.setPhotoUrl(signUpRequest.getPhotoUrl());
        user.setProvider(AuthProvider.LOCAL);
        // default to disabled until email verified:
        user.setEnabled(false);
        user.setEmailVerified(false);
        // fixed: default ROLE_USER when none supplied
        Set<String> strRoles = signUpRequest.getRoles();
        Set<Role> roles = new HashSet<>();
        if (strRoles == null || strRoles.isEmpty()) {
            Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("Error: Role not found."));
            roles.add(userRole);
        } else {
            for (String r : strRoles) {
                ERole e = switch (r.toLowerCase()) {
                    case "admin"     -> ERole.ROLE_ADMIN;
                    case "mod", "moderator" -> ERole.ROLE_MODERATOR;
                    default          -> ERole.ROLE_USER;
                };
                Role role = roleRepository.findByName(e)
                        .orElseThrow(() -> new RuntimeException("Error: Role not found."));
                roles.add(role);
            }
        }
        user.setRoles(roles);

        // 1) Save user (disabled + emailVerified=false by default)
        userRepository.save(user);

        // 2) Generate & send verification email
        String token = tokenService.createToken(user);
        emailService.sendVerificationEmail(user.getEmail(), token);

        return new MessageResponse(
                "User registered successfully! " +
                        "Please check your email to verify your account."
        );
    }
}
