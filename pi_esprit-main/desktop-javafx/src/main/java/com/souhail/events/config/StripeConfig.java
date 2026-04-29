package com.souhail.events.config;

import com.stripe.Stripe;

import java.io.InputStream;
import java.util.Properties;

public final class StripeConfig {

    private StripeConfig() {}

    public static void init() {
        String key = resolveKey();
        if (key == null || key.isBlank()) {
            System.err.println(
                "[WARN] Cle Stripe absente (env STRIPE_SECRET_KEY ou stripe.properties). Paiements desactives.");
            return;
        }
        Stripe.apiKey = key;
        System.out.println("[INFO] Stripe configure (mode test).");
    }

    public static boolean isConfigured() {
        return Stripe.apiKey != null && !Stripe.apiKey.isBlank();
    }

    /**
     * Priorite : variable d'environnement STRIPE_SECRET_KEY, puis stripe.properties dans resources.
     * L'env var est recommande en prod ; le fichier est pratique en dev local.
     */
    private static String resolveKey() {
        String env = System.getenv("STRIPE_SECRET_KEY");
        if (env != null && !env.isBlank()) return env;

        try (InputStream in = StripeConfig.class.getResourceAsStream("/stripe.properties")) {
            if (in == null) return null;
            Properties p = new Properties();
            p.load(in);
            String v = p.getProperty("stripe.secret.key");
            return (v == null || v.isBlank()) ? null : v.trim();
        } catch (Exception e) {
            return null;
        }
    }
}
