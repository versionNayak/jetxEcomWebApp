package com.example.payment.provider;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class AdyenPaymentProvider implements PaymentProvider {

    private final CredentialsService credentialsService;
    private final WebClient webClient;

    public AdyenPaymentProvider(CredentialsService credentialsService) {
        this.credentialsService = credentialsService;
        this.webClient = WebClient.builder().baseUrl("https://checkout-test.adyen.com").build();
    }

    @Override
    public Response charge(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        // Mock behavior: Adyen may return action requiring redirect for 3DS
        if (metadata != null && metadata.containsKey("force3ds")) {
            Map<String,String> data = new HashMap<>();
            data.put("3ds_redirect", "https://mock-adyen-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey);
            return new Response(false, "Action required", data);
        }
        Map<String,String> data = new HashMap<>();
        data.put("provider_txn", "adyen_txn_" + System.currentTimeMillis());
        return new Response(true, "Charged via Adyen (mock)", data);
    }

    @Override
    public ThreeDSession initiate3DS(Double amount, Long orderId, String idempotencyKey, Map<String, String> metadata) throws Exception {
        return new ThreeDSession("https://mock-adyen-3ds.local/redirect?orderId=" + orderId + "&idempotencyKey=" + idempotencyKey, Map.of());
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
    public String buildOAuthAuthorizeUrl() { return "https://accounts.adyen.com/oauth2/authorize?client_id=__CLIENT__"; }

    @Override
    public OAuthToken exchangeOAuthCode(String code) throws Exception {
        return new OAuthToken("adyen_access_"+code, "adyen_refresh_"+code, 3600);
    }
}

