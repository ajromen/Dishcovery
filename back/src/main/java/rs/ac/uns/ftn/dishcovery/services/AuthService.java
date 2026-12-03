package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.auth.AuthResponse;
import rs.ac.uns.ftn.dishcovery.dto.auth.LoginRequest;
import rs.ac.uns.ftn.dishcovery.dto.auth.RegisterRequest;
import rs.ac.uns.ftn.dishcovery.dto.auth.ResetPasswordRequest;
import rs.ac.uns.ftn.dishcovery.enums.EmailTokenType;
import rs.ac.uns.ftn.dishcovery.models.*;
import rs.ac.uns.ftn.dishcovery.repositories.*;
import rs.ac.uns.ftn.dishcovery.security.JwtService;
import rs.ac.uns.ftn.dishcovery.security.TokenUtils;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Duration VERIFY_TTL = Duration.ofHours(24);
    private static final Duration RESET_TTL = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailTokenRepository emailTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final LocationService locationService;

    @Value("${app.refresh-ttl-days}")
    private long refreshTtlDays;

    @Transactional
    public void register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        if (userRepository.existsByEmail(req.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");

        User user = new User();
        user.setUsername(req.username());
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setLocation(locationService.resolveOrCreate(
                req.country(), req.region(), req.city()));
        userRepository.save(user);

        String raw = createEmailToken(user, EmailTokenType.VERIFY_EMAIL, VERIFY_TTL);
        emailService.sendVerificationEmail(user.getEmail(), raw);
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        EmailToken token = consumeEmailToken(rawToken, EmailTokenType.VERIFY_EMAIL);
        token.getUser().setEmailVerified(true);
    }


    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmailOrUsername(req.login().toLowerCase(), req.login())
                .filter(u -> passwordEncoder.matches(req.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!user.isEmailVerified())
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Email not verified");

        return issueTokens(user);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken token = refreshTokenRepository.findByTokenHash(TokenUtils.sha256(rawRefreshToken))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (token.isRevoked()) {
            refreshTokenRepository.revokeAllByUser(token.getUser());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token reused");
        }
        if (token.getExpiresAt().isBefore(Instant.now()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired");

        token.setRevoked(true);
        return issueTokens(token.getUser());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(TokenUtils.sha256(rawRefreshToken))
                .ifPresent(t -> t.setRevoked(true));
    }

    @Transactional
    public void forgotPassword(String email) {
        userRepository.findByEmail(email.toLowerCase()).ifPresent(user -> {
            String raw = createEmailToken(user, EmailTokenType.PASSWORD_RESET, RESET_TTL);
            emailService.sendPasswordResetEmail(user.getEmail(), raw);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        EmailToken token = consumeEmailToken(req.token(), EmailTokenType.PASSWORD_RESET);
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        refreshTokenRepository.revokeAllByUser(user);
    }

    private AuthResponse issueTokens(User user) {
        String access = jwtService.generateAccessToken(user);

        String rawRefresh = TokenUtils.generateRaw();
        RefreshToken rt = new RefreshToken();
        rt.setTokenHash(TokenUtils.sha256(rawRefresh));
        rt.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshTtlDays)));
        rt.setUser(user);
        refreshTokenRepository.save(rt);

        return new AuthResponse(access, rawRefresh);
    }

    private String createEmailToken(User user, EmailTokenType type, Duration ttl) {
        String raw = TokenUtils.generateRaw();
        EmailToken t = new EmailToken();
        t.setTokenHash(TokenUtils.sha256(raw));
        t.setType(type);
        t.setExpiresAt(Instant.now().plus(ttl));
        t.setUser(user);
        emailTokenRepository.save(t);
        return raw;
    }

    private EmailToken consumeEmailToken(String raw, EmailTokenType type) {
        EmailToken token = emailTokenRepository.findByTokenHashAndType(TokenUtils.sha256(raw), type)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid token"));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token expired or already used");
        token.setUsed(true);
        return token;
    }
}