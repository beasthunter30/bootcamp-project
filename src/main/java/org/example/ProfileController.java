package org.example;

import java.security.Principal;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
class ProfileController {
    private final ProfileService service;
    ProfileController(ProfileService service) { this.service = service; }

    @GetMapping("/api/csrf")
    Map<String, String> csrf(CsrfToken token) {
        return Map.of("parameterName", token.getParameterName(), "token", token.getToken());
    }

    @PostMapping("/signup")
    ResponseEntity<?> signup(@RequestParam("username") String username, @RequestParam("password") String password) {
        try {
            service.register(username, password);
            return ResponseEntity.status(201).body(Map.of("message", "Account created. Sign in."));
        } catch (DuplicateKeyException e) {
            return ResponseEntity.status(409).body(Map.of("message", "Username unavailable."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/api/profile")
    ProfileService.Profile profile(Principal principal) { return service.read(principal.getName()); }

    @PostMapping("/api/profile")
    ResponseEntity<?> update(Principal principal, @RequestParam(name="firstName", defaultValue="") String firstName,
            @RequestParam(name="lastName", defaultValue="") String lastName, @RequestParam(name="email", defaultValue="") String email,
            @RequestParam(name="phone", defaultValue="") String phone) {
        try {
            service.update(principal.getName(), firstName, lastName, email, phone);
            return ResponseEntity.ok(Map.of("message", "Profile saved."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}
