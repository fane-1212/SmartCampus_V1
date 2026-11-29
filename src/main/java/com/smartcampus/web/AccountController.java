package com.smartcampus.web;

import com.smartcampus.service.LoginService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** SC-15 : création d'un compte avec une adresse e-mail institutionnelle. */
@RestController
@RequestMapping("/api/auth")
public class AccountController {

  private final LoginService loginService;

  public AccountController(LoginService loginService) {
    this.loginService = loginService;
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

  public record RegisterRequest(String email, String password) {}
}
