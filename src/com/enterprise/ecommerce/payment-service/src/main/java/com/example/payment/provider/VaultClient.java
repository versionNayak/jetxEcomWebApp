package com.example.payment.provider;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class VaultClient {

    private final WebClient webClient;
    private final String vaultToken;
    private final String mountPath;

    public VaultClient(@Value("${VAULT_ADDR:}") String vaultAddr, @Value("${VAULT_TOKEN:}") String vaultToken, @Value("${VAULT_MOUNT:secret}") String mountPath) {
        this.vaultToken = vaultToken;
        this.mountPath = mountPath == null || mountPath.isBlank() ? "secret" : mountPath;
        if (vaultAddr != null && !vaultAddr.isBlank()) {
            this.webClient = WebClient.builder().baseUrl(vaultAddr).build();
        } else {
            this.webClient = null;
        }
    }

    public String getSecret(String key) {
        if (webClient == null || vaultToken == null || vaultToken.isBlank()) return null;
        try {
            // Try KV v2 path: /v1/{mount}/data/{key}
            String path = "/v1/" + mountPath + "/data/" + key;
            Mono<String> mono = webClient.get()
                    .uri(path)
                    .header("X-Vault-Token", vaultToken)
                    .retrieve()
                    .bodyToMono(String.class);
            return mono.block(); // raw JSON; CredentialsService will parse if needed
        } catch (Exception ex) {
            return null;
        }
    }
}

