package com.smartcampus.web;

import com.smartcampus.service.LoginService;
import com.smartcampus.service.PasswordResetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** SC-15 (création de compte) et SC-17 (mot de passe oublié). */
@RestController
@RequestMapping("/api/auth")
public class AccountController {

  @org.springframework.beans.factory.annotation.Value("${campus.demo.mailbox:false}")
  private boolean demoMailbox;

  private final LoginService loginService;
  private final PasswordResetService passwordResetService;

  public AccountController(LoginService loginService, PasswordResetService passwordResetService) {
    this.loginService = loginService;
    this.passwordResetService = passwordResetService;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody RegisterRequest body) {
    LoginService.OperationResult result = loginService.register(body.email(), body.password());
    return switch (result.outcome()) {
      case OK -> ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", result.message()));
      case CONFLICT -> ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", result.message()));
      case INVALID -> ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.message()));
    };
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest body) {
    var issued = passwordResetService.requestReset(body.email());
    // Local Compose demo only. No code in the HTTP response or application logs.
    if (demoMailbox && issued.isPresent()) {
      var dir = java.nio.file.Path.of("/dev/shm");
      try {
        var tmp = java.nio.file.Files.createTempFile(dir, "campus-", ".tmp",
            java.nio.file.attribute.PosixFilePermissions.asFileAttribute(
                java.nio.file.attribute.PosixFilePermissions.fromString("rw-------")));
        try {
          java.nio.file.Files.writeString(tmp, issued.get());
          java.nio.file.Files.move(tmp, dir.resolve("campus-reset"),
              java.nio.file.StandardCopyOption.ATOMIC_MOVE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } finally {
          java.nio.file.Files.deleteIfExists(tmp);
        }
      } catch (java.io.IOException e) {
        throw new IllegalStateException("Boîte de démonstration indisponible", e);
      }
    }
    // Même réponse que le compte existe ou non, pour ne pas révéler les comptes.
    return ResponseEntity.ok(
        Map.of("message", "Si cette adresse existe, un code valable 15 minutes a été généré. En démonstration, demandez-le au responsable du poste."));
  }

  @PostMapping("/reset-password")
  public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest body) {
    LoginService.OperationResult result =
        passwordResetService.confirmReset(body.token(), body.newPassword());
    if (!result.success()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.message()));
    }
    return ResponseEntity.ok(Map.of("message", result.message()));
  }

  public record RegisterRequest(String email, String password) {}

  public record ForgotPasswordRequest(String email) {}

  public record ResetPasswordRequest(String token, String newPassword) {}
}
