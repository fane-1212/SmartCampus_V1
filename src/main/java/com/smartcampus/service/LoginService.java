package com.smartcampus.service;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Service de connexion (AUTH). Complété par SC-11 ; tests dans SC-14.
 */
public class LoginService {

    /** Domaine institutionnel accepté pour la création de compte (SC-15). */
    public static final String INSTITUTIONAL_DOMAIN = "@ensa.ma";
    public static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern INSTITUTIONAL_EMAIL =
            Pattern.compile("^[a-z0-9._%+-]+@ensa\\.ma$");

    private final Map<String, UserAccount> users = new ConcurrentHashMap<>();
    private final Map<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final int maxFailedAttempts;

    public LoginService() {
        this(3);
    }

    public LoginService(int maxFailedAttempts) {
        this.maxFailedAttempts = maxFailedAttempts;
        registerUser("etudiant@ensa.ma", "motdepasse123", "ETUDIANT");
        registerUser("admin@ensa.ma", "admin12345", "ADMIN");
        registerUser("prof@ensa.ma", "prof12345", "PROFESSEUR");
    }

    public void registerUser(String email, String password) {
        registerUser(email, password, "ETUDIANT");
    }

    public void registerUser(String email, String password, String role) {
        users.put(email, new UserAccount(password, role));
    }

    public LoginResult login(String email, String password) {
        if (email == null || email.isBlank()) {
            return LoginResult.failure("L'e-mail est obligatoire.");
        }
        if (password == null || password.isBlank()) {
            return LoginResult.failure("Le mot de passe est obligatoire.");
        }

        UserAccount account = users.get(email);
        if (account != null && account.password().equals(password)) {
            failedAttempts.remove(email);
            return LoginResult.ok(account.role());
        }

        int attempts = failedAttempts.merge(email, 1, Integer::sum);
        if (attempts >= maxFailedAttempts) {
            return LoginResult.failure("Compte temporairement bloqué après plusieurs tentatives.");
        }
        return LoginResult.failure("E-mail ou mot de passe incorrect.");
    }

    /** SC-15 : création d'un compte avec une adresse e-mail institutionnelle. */
    public OperationResult register(String email, String password) {
        String normalized = normalizeEmail(email);
        if (normalized.isEmpty()) {
            return OperationResult.invalid("L'e-mail est obligatoire.");
        }
        if (!INSTITUTIONAL_EMAIL.matcher(normalized).matches()) {
            return OperationResult.invalid(
                    "Seule une adresse e-mail institutionnelle (" + INSTITUTIONAL_DOMAIN + ") est acceptée.");
        }
        OperationResult passwordCheck = checkPasswordPolicy(password);
        if (!passwordCheck.success()) {
            return passwordCheck;
        }
        UserAccount created = users.putIfAbsent(normalized, new UserAccount(password, "ETUDIANT"));
        if (created != null) {
            return OperationResult.conflict("Un compte existe déjà avec cet e-mail.");
        }
        return OperationResult.ok("Compte créé avec succès.");
    }

    public boolean userExists(String email) {
        return users.containsKey(normalizeEmail(email));
    }

    /** SC-17 : définit un nouveau mot de passe (appelé après validation du jeton de réinitialisation). */
    public OperationResult resetPassword(String email, String newPassword) {
        String normalized = normalizeEmail(email);
        UserAccount account = users.get(normalized);
        if (account == null) {
            return OperationResult.invalid("Compte introuvable.");
        }
        OperationResult passwordCheck = checkPasswordPolicy(newPassword);
        if (!passwordCheck.success()) {
            return passwordCheck;
        }
        users.put(normalized, new UserAccount(newPassword, account.role()));
        failedAttempts.remove(normalized);
        return OperationResult.ok("Mot de passe mis à jour.");
    }

    private static OperationResult checkPasswordPolicy(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return OperationResult.invalid(
                    "Le mot de passe doit contenir au moins " + MIN_PASSWORD_LENGTH + " caractères.");
        }
        return OperationResult.ok(null);
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public int getFailedAttempts(String email) {
        return failedAttempts.getOrDefault(email, 0);
    }

    public record UserAccount(String password, String role) {}

    public record LoginResult(boolean success, String message, String role) {
        public static LoginResult ok(String role) {
            return new LoginResult(true, null, role);
        }

        public static LoginResult failure(String message) {
            return new LoginResult(false, message, null);
        }
    }

    public enum Outcome { OK, INVALID, CONFLICT }

    public record OperationResult(Outcome outcome, String message) {
        public static OperationResult ok(String message) {
            return new OperationResult(Outcome.OK, message);
        }

        public static OperationResult invalid(String message) {
            return new OperationResult(Outcome.INVALID, message);
        }

        public static OperationResult conflict(String message) {
            return new OperationResult(Outcome.CONFLICT, message);
        }

        public boolean success() {
            return outcome == Outcome.OK;
        }
    }
}
