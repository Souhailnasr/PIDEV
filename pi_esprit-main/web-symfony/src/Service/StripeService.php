<?php

namespace App\Service;

use App\Entity\Evenement;
use Stripe\Checkout\Session;
use Stripe\Stripe;
use Symfony\Component\Routing\Generator\UrlGeneratorInterface;

class StripeService
{
    public function __construct(
        private string $secretKey,
        private UrlGeneratorInterface $urlGenerator
    ) {
        if ($this->secretKey) {
            Stripe::setApiKey($this->secretKey);
        }
    }

    public function isConfigured(): bool
    {
        return !empty($this->secretKey);
    }

    public function createCheckoutSession(Evenement $event, int $nbPlaces, int $reservationId): Session
    {
        if (!$this->isConfigured()) {
            throw new \RuntimeException('STRIPE_SECRET_KEY non configure.');
        }

        $unitAmountCents = (int) round(((float) $event->getPrix()) * 100);

        // Stripe remplace litteralement {CHECKOUT_SESSION_ID} dans l'URL a l'arrivee du client.
        // Il faut ajouter ce placeholder APRES generation pour ne pas qu'il soit URL-encode en %7B%7D.
        $successBase = $this->urlGenerator->generate(
            'app_paiement_success',
            ['id' => $reservationId],
            UrlGeneratorInterface::ABSOLUTE_URL
        );
        $cancelUrl = $this->urlGenerator->generate(
            'app_paiement_cancel',
            ['id' => $reservationId],
            UrlGeneratorInterface::ABSOLUTE_URL
        );

        return Session::create([
            'mode' => 'payment',
            'line_items' => [[
                'quantity' => $nbPlaces,
                'price_data' => [
                    'currency' => 'eur',
                    'unit_amount' => $unitAmountCents,
                    'product_data' => [
                        'name' => $event->getTitre(),
                        'description' => $event->getLieu() . ' - ' . $event->getDateEvent()?->format('d/m/Y H:i'),
                    ],
                ],
            ]],
            'success_url' => $successBase . '?session_id={CHECKOUT_SESSION_ID}',
            'cancel_url'  => $cancelUrl,
            'metadata'    => ['reservation_id' => (string) $reservationId],
        ]);
    }

    public function retrieveSession(string $sessionId): Session
    {
        return Session::retrieve($sessionId);
    }
}
