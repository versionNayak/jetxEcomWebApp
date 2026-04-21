package com.example.payment.provider;

public interface CredentialsService {
    // Retrieve a secret value for a provider key (e.g., stripe.apiKey)
    String getSecret(String key);
}

