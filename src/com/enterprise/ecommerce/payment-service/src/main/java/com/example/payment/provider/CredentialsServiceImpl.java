package com.example.payment.provider;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class CredentialsServiceImpl implements CredentialsService {

    private final Environment env;
    private final VaultClient vaultClient;
    private final ObjectMapper objectMapper;

    public CredentialsServiceImpl(Environment env, VaultClient vaultClient, ObjectMapper objectMapper) {
        this.env = env;
        this.vaultClient = vaultClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public String getSecret(String key) {
        // 1) check environment variables
        String fromEnv = System.getenv(key.replace('.', '_').toUpperCase());
        if (fromEnv != null && !fromEnv.isBlank()) return fromEnv;

        // 2) check system properties
        String fromSys = System.getProperty(key);
        if (fromSys != null && !fromSys.isBlank()) return fromSys;

        // 3) fallback to Spring environment (application.yml)
        String fromEnvProp = env.getProperty(key);
        if (fromEnvProp != null && !fromEnvProp.isBlank()) return fromEnvProp;

        // 4) try Vault (KV v2)
        try {
            String vaultRaw = vaultClient.getSecret(key);
            if (vaultRaw != null && !vaultRaw.isBlank()) {
                // try to parse common Vault KV v2 response
                JsonNode root = objectMapper.readTree(vaultRaw);
                // common path: data.data
                if (root.has("data")) {
                    JsonNode d = root.get("data");
                    if (d.has("data")) {
                        JsonNode inner = d.get("data");
                        // if the key exists in inner, return it, otherwise if inner is single entry, return its value
                        if (inner.has(key)) return inner.get(key).asText();
                        if (inner.fields().hasNext()) return inner.fields().next().getValue().asText();
                    }
                }
                // fallback: return raw string
                return vaultRaw;
            }
        } catch (Exception ex) {
            // ignore
        }

        return null;
    }
}
