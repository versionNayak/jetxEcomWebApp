package com.example.payment.provider;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class PayPalPaymentProvider implements PaymentProvider {

    private final CredentialsService credentialsService;
    private final WebClient webClient;

    public PayPalPaymentProvider(CredentialsService credentialsService) {
        this.credentialsService = credentialsService;
        this.webClient = WebClient.builder().baseUrl("https://api.paypal.com").build();
    }

    @Override
    public Response charge(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        // Mock: simulate that PayPal sometimes requires 3DS for high amounts
        if (amount != null && amount > 1000.0) {
            Map<String,String> data = new HashMap<>();
            data.put("3ds_redirect", "https://mock-paypal-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey);
            return new Response(false, "Requires 3DS", data);
        }
        Map<String,String> data = new HashMap<>();
        data.put("provider_txn", "paypal_txn_" + System.currentTimeMillis());
        return new Response(true, "Charged via PayPal (mock)", data);
    }

    @Override
    public ThreeDSession initiate3DS(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        return new ThreeDSession("https://mock-paypal-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey, Map.of());
    }

    @Override
    public ThreeDSResult handle3DSCallback(Map<String, String> params) throws Exception {
        String status = params.getOrDefault("status", "ok");
        if ("ok".equalsIgnoreCase(status) || "success".equalsIgnoreCase(status)) {
            return new ThreeDSResult(true, "3DS success");
        }
        return new ThreeDSResult(false, "3DS failed: " + status);
    }

    @Override
    public String buildOAuthAuthorizeUrl() { return "https://www.paypal.com/signin/authorize?client_id=__CLIENT__"; }

    @Override
    public OAuthToken exchangeOAuthCode(String code) throws Exception {
        return new OAuthToken("paypal_access_"+code, "paypal_refresh_"+code, 3600);
    }
}

