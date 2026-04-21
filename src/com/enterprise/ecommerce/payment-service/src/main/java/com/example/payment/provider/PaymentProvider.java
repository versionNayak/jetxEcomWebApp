package com.example.payment.provider;

import java.util.Map;

public interface PaymentProvider {
    Response charge(Double amount, Long orderId, String idempotencyKey, Map<String,String> metadata) throws Exception;

    // 3DS initiation (returns redirect URL or provider-specific data)
    ThreeDSession initiate3DS(Double amount, Long orderId, String idempotencyKey, Map<String,String> metadata) throws Exception;

    // Handle 3DS callback (provider-specific)
    ThreeDSResult handle3DSCallback(Map<String,String> params) throws Exception;

    // For providers that use OAuth (e.g., merchant onboarding), build auth URL
    String buildOAuthAuthorizeUrl();

    // Exchange OAuth code for tokens
    OAuthToken exchangeOAuthCode(String code) throws Exception;

    // logical name of the provider (e.g., "stripe", "paypal")
    default String getName() { return this.getClass().getSimpleName().toLowerCase().replace("paymentprovider",""); }

    class Response {
        private final boolean success;
        private final String message;
        private final Map<String,String> data;

        public Response(boolean success, String message, Map<String,String> data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Map<String,String> getData() { return data; }
    }

    class ThreeDSession {
        private final String redirectUrl; // if browser redirect required
        private final Map<String,String> data; // provider specific payload
        public ThreeDSession(String redirectUrl, Map<String,String> data) { this.redirectUrl = redirectUrl; this.data = data; }
        public String getRedirectUrl(){return redirectUrl;} public Map<String,String> getData(){return data;}
    }

    class ThreeDSResult {
        private final boolean success;
        private final String message;
        public ThreeDSResult(boolean success, String message) { this.success = success; this.message = message; }
        public boolean isSuccess(){return success;} public String getMessage(){return message;}
    }

    class OAuthToken {
        private final String accessToken;
        private final String refreshToken;
        private final long expiresIn;
        public OAuthToken(String accessToken, String refreshToken, long expiresIn) { this.accessToken = accessToken; this.refreshToken = refreshToken; this.expiresIn = expiresIn; }
        public String getAccessToken(){return accessToken;} public String getRefreshToken(){return refreshToken;} public long getExpiresIn(){return expiresIn;}
    }
}
