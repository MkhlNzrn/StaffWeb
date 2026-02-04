package com.example.staffweb.web;

import com.example.staffweb.services.LicenseGenerationService;
import com.example.staffweb.web.dto.PasswordRequest;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/license")
public class LicenseController {

    private final LicenseGenerationService licenseGenerationService;

    @Value("${license.generator.password}")
    private String pagePassword;

    private final ConcurrentHashMap<String, Long> tokens = new ConcurrentHashMap<>();

    private static final long TTL_MS = 6 * 60 * 60 * 1000;

    @PostMapping("/auth")
    public ResponseEntity<String> auth(@RequestBody PasswordRequest req) {
        if (req == null || req.password() == null || !pagePassword.equals(req.password())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("INVALID_PASSWORD");
        }
        String token = UUID.randomUUID().toString();
        tokens.put(token, System.currentTimeMillis() + TTL_MS);
        return ResponseEntity.ok(token);
    }

    @GetMapping("/")
    public ResponseEntity<String> getLicenseKey(
            @NotNull @RequestParam String deviceId,
            @RequestHeader(name = "X-LICENSE-TOKEN", required = false) String token
    ) throws Exception {

        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("NO_TOKEN");
        }
        Long exp = tokens.get(token);
        if (exp == null || exp < System.currentTimeMillis()) {
            tokens.remove(token);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("TOKEN_EXPIRED");
        }

        return ResponseEntity.ok(licenseGenerationService.makeKey(deviceId));
    }
}