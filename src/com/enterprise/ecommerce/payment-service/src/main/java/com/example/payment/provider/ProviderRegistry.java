// ProviderRegistry: discovers PaymentProvider beans and exposes lookup by name
package com.example.payment.provider;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ProviderRegistry {
    private final Map<String, PaymentProvider> providers = new HashMap<>();

    public ProviderRegistry(List<PaymentProvider> providerList) {
        for (PaymentProvider p : providerList) {
            providers.put(p.getName(), p);
        }
    }

    public PaymentProvider get(String name) {
        PaymentProvider p = providers.get(name);
        if (p == null) throw new IllegalArgumentException("Unknown payment provider: " + name);
        return p;
    }

    public Map<String, PaymentProvider> getAll() { return providers; }
}

