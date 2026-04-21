package com.example.payment.provider;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class StripePaymentProvider implements PaymentProvider {

    private final CredentialsService credentialsService;
    private final WebClient webClient;

    public StripePaymentProvider(CredentialsService credentialsService) {
        this.credentialsService = credentialsService;
        this.webClient = WebClient.builder().baseUrl("https://api.stripe.com").build();
    }

    @Override
    public Response charge(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        // Mock implementation for local/dev: simulate 3DS if metadata contains 3ds=true
        if (metadata != null && "true".equalsIgnoreCase(metadata.getOrDefault("3ds", "false"))) {
            Map<String,String> data = new HashMap<>();
            data.put("3ds_redirect", "https://mock-stripe-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey);
            return new Response(false, "Requires 3DS", data);
        }

        // Otherwise simulate charge success
        Map<String,String> data = new HashMap<>();
        data.put("provider_txn", "stripe_txn_" + System.currentTimeMillis());
        return new Response(true, "Charged via Stripe (mock)", data);
    }

    @Override
    public ThreeDSession initiate3DS(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        // Not used in mock (charge returns 3ds_redirect)
        return new ThreeDSession("https://mock-stripe-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey, Map.of());
    }

    @Override
    public ThreeDSResult handle3DSCallback(Map<String, String> params) throws Exception {
        // Simulate verification of 3DS callback
        String status = params.getOrDefault("status", "ok");
        if ("ok".equalsIgnoreCase(status) || "success".equalsIgnoreCase(status)) {
            return new ThreeDSResult(true, "3DS success");
        }
        return new ThreeDSResult(false, "3DS failed: " + status);
    }

    @Override
    public String buildOAuthAuthorizeUrl() { return "https://connect.stripe.com/oauth/authorize?response_type=code&client_id=__CLIENT__"; }

    @Override
    public OAuthToken exchangeOAuthCode(String code) throws Exception {
        // Mock exchange
        return new OAuthToken("stripe_access_"+code, "stripe_refresh_"+code, 3600);
    }
}

