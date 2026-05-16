package com.example.backend.security.services;

import com.example.backend.model.AuthProvider;
import com.example.backend.model.User;
import com.example.backend.repository.UserRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User Not Found with username: " + username));

        // Prevent login until local users verify their email
        if (user.getProvider() == AuthProvider.LOCAL && !user.isEmailVerified()) {
            throw new DisabledException("Please verify your email before logging in.");
        }

        return UserDetailsImpl.build(user);
    }
}
