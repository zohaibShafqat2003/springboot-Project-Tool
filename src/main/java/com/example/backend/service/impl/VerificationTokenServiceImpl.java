package com.example.backend.service.impl;

import com.example.backend.model.User;
import com.example.backend.model.VerificationToken;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.VerificationTokenRepository;
import com.example.backend.service.VerificationTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class VerificationTokenServiceImpl implements VerificationTokenService {

    private final VerificationTokenRepository repo;
    private final UserRepository userRepository;

    public VerificationTokenServiceImpl(VerificationTokenRepository repo,
                                        UserRepository userRepository) {
        this.repo = repo;
        this.userRepository = userRepository;
    }

    @Override
    public String createToken(User user) {
        String token = UUID.randomUUID().toString();
        Instant expiry = Instant.now().plus(24, ChronoUnit.HOURS);
        VerificationToken vt = new VerificationToken(token, user, expiry);
        repo.save(vt);
        return token;
    }

    @Override
    @Transactional
    public boolean verifyToken(String token) {
        Optional<VerificationToken> opt = repo.findByToken(token)
                .filter(vt -> vt.getExpiryDate().isAfter(Instant.now()));

        if (opt.isEmpty()) {
            return false;
        }

        VerificationToken vt = opt.get();
        User user = vt.getUser();

        // mark email as verified
        user.setEmailVerified(true);
        // re-enable the account now that it's verified
        user.setEnabled(true);
        userRepository.save(user);

        // remove this one-time token so it can't be reused
        repo.delete(vt);

        return true;
    }
}
