<?php

namespace App\Service;

use Endroid\QrCode\Builder\Builder;
use Endroid\QrCode\Encoding\Encoding;
use Endroid\QrCode\ErrorCorrectionLevel;
use Endroid\QrCode\Writer\PngWriter;

class QrCodeService
{
    public function __construct(
        private string $billetSecret,
        private string $billetBaseUrl
    ) {}

    /** Token deterministe et non forgeable (HMAC-SHA256 tronque). Identique en JavaFX. */
    public function token(int $reservationId): string
    {
        return substr(hash_hmac('sha256', (string) $reservationId, $this->billetSecret), 0, 16);
    }

    /** URL publique de validation du billet. Meme format cote JavaFX. */
    public function buildPayload(int $reservationId): string
    {
        return rtrim($this->billetBaseUrl, '/') . '/billet/' . $reservationId . '/' . $this->token($reservationId);
    }

    public function verifyToken(int $reservationId, string $token): bool
    {
        return hash_equals($this->token($reservationId), $token);
    }

    public function generatePng(string $payload, int $size = 300): string
    {
        $builder = new Builder(
            writer: new PngWriter(),
            data: $payload,
            encoding: new Encoding('UTF-8'),
            errorCorrectionLevel: ErrorCorrectionLevel::Medium,
            size: $size,
            margin: 10,
        );
        return $builder->build()->getString();
    }
}
