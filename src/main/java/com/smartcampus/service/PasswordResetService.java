package com.smartcampus.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SC-17 : réinitialisation du mot de passe oublié.
 *
 * Le jeton est à usage unique et expire après un délai configurable.
 * Il n'y a pas d'envoi d'e-mail dans ce TP : le jeton est écrit dans les logs
 * (simulation d'envoi) et n'est jamais renvoyé dans la réponse HTTP.
 */
@Service
public class PasswordResetService {

    private static final Logger LOG = LoggerFactory.getLogger(PasswordResetService.class);

    private final LoginService loginService;
    private final long ttlSeconds;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, ResetEntry> tokens = new ConcurrentHashMap<>();

    @Autowired
    public PasswordResetService(
            LoginService loginService,
            @Value("${smartcampus.auth.reset-token-ttl-seconds:900}") long ttlSeconds) {
        this(loginService, ttlSeconds, Clock.systemUTC());
    }

    PasswordResetService(LoginService loginService, long ttlSeconds, Clock clock) {
        this.loginService = loginService;
        this.ttlSeconds = ttlSeconds;
        this.clock = clock;
    }

    /**
     * Crée un jeton si le compte existe. Le résultat est vide pour un compte inconnu ;
     * l'appelant doit répondre de la même façon dans les deux cas.
     */
    public Optional<String> requestReset(String email) {
        if (!loginService.userExists(email)) {
            return Optional.empty();
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.put(token, new ResetEntry(email.trim().toLowerCase(), clock.instant().plusSeconds(ttlSeconds)));
        LOG.info("Réinitialisation demandée pour {} (simulation d'e-mail), jeton : {}", email.trim(), token);
        return Optional.of(token);
    }

    public LoginService.OperationResult confirmReset(String token, String newPassword) {
        ResetEntry entry = token == null ? null : tokens.get(token);
        if (entry == null) {
            return LoginService.OperationResult.invalid("Jeton invalide ou déjà utilisé.");
        }
        if (clock.instant().isAfter(entry.expiresAt())) {
            tokens.remove(token);
            return LoginService.OperationResult.invalid("Jeton expiré.");
        }
        LoginService.OperationResult result = loginService.resetPassword(entry.email(), newPassword);
        if (result.success()) {
            tokens.remove(token);
        }
        return result;
    }

    private record ResetEntry(String email, Instant expiresAt) {}
}
