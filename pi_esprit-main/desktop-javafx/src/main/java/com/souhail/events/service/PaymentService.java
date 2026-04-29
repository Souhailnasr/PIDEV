package com.souhail.events.service;

import com.souhail.events.config.StripeConfig;
import com.souhail.events.model.Evenement;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Encapsule l'API Stripe (Checkout Session).
 * Retourne l'URL hostee par Stripe - a ouvrir dans une WebView.
 */
public class PaymentService {

    /**
     * Cree une Checkout Session et retourne l'URL hostee.
     * @throws StripeException si la cle n'est pas configuree ou si l'appel echoue
     */
    public Session createCheckoutSession(Evenement event, int nbPlaces, int reservationId) throws StripeException {
        if (!StripeConfig.isConfigured()) {
            throw new IllegalStateException(
                "STRIPE_SECRET_KEY non defini. Configure la variable d'environnement avant de payer.");
        }
        long amountCents = event.getPrix()
            .multiply(BigDecimal.valueOf(nbPlaces))
            .multiply(BigDecimal.valueOf(100))
            .setScale(0, RoundingMode.HALF_UP)
            .longValueExact();

        SessionCreateParams params = SessionCreateParams.builder()
            .setMode(SessionCreateParams.Mode.PAYMENT)
            .setSuccessUrl("https://example.com/success?resa=" + reservationId)
            .setCancelUrl("https://example.com/cancel?resa=" + reservationId)
            .addLineItem(
                SessionCreateParams.LineItem.builder()
                    .setQuantity((long) nbPlaces)
                    .setPriceData(
                        SessionCreateParams.LineItem.PriceData.builder()
                            .setCurrency("eur")
                            .setUnitAmount(amountCents / nbPlaces)
                            .setProductData(
                                SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                    .setName(event.getTitre())
                                    .setDescription(event.getLieu() + " - " + event.getDateEvent())
                                    .build())
                            .build())
                    .build())
            .putMetadata("reservation_id", String.valueOf(reservationId))
            .build();

        return Session.create(params);
    }
}
