// Controller for provider callbacks (3DS) and OAuth flows
package com.example.payment.controller;

import com.example.payment.provider.PaymentProvider;
import com.example.payment.provider.ProviderRegistry;
import com.example.payment.service.PaymentProcessor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/providers")
public class ProviderController {

    private final ProviderRegistry registry;
    private final PaymentProcessor paymentProcessor;

    public ProviderController(ProviderRegistry registry, PaymentProcessor paymentProcessor) {
        this.registry = registry;
        this.paymentProcessor = paymentProcessor;
    }

    // 3DS callback endpoint that providers can call (or gateway forwards)
    @PostMapping("/{provider}/3ds/callback")
    public ResponseEntity<?> threeDSCallback(@PathVariable String provider, @RequestParam Map<String,String> params) {
        try {
            PaymentProvider p = registry.get(provider);
            PaymentProvider.ThreeDSResult result = p.handle3DSCallback(params);
            // provider should include idempotencyKey in params
            String idempotencyKey = params.get("idempotencyKey");
            if (idempotencyKey == null) return ResponseEntity.badRequest().body("missing idempotencyKey");
            paymentProcessor.finalize3DS(idempotencyKey, result);
            return ResponseEntity.ok(Map.of("status", result.isSuccess() ? "OK" : "FAILED", "message", result.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

    // OAuth authorize URL for a provider (redirect user to provider authorization)
    @GetMapping("/{provider}/oauth/authorize")
    public ResponseEntity<?> oauthAuthorize(@PathVariable String provider) {
        try {
            PaymentProvider p = registry.get(provider);
            String url = p.buildOAuthAuthorizeUrl();
            return ResponseEntity.ok(Map.of("url", url));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }

    // OAuth callback to exchange code for tokens (provider posts code here)
    @PostMapping("/{provider}/oauth/callback")
    public ResponseEntity<?> oauthCallback(@PathVariable String provider, @RequestParam String code) {
        try {
            PaymentProvider p = registry.get(provider);
            PaymentProvider.OAuthToken token = p.exchangeOAuthCode(code);
            return ResponseEntity.ok(Map.of("accessToken", token.getAccessToken(), "refreshToken", token.getRefreshToken(), "expiresIn", token.getExpiresIn()));
        } catch (Exception ex) {
            return ResponseEntity.status(500).body(Map.of("error", ex.getMessage()));
        }
    }
}

