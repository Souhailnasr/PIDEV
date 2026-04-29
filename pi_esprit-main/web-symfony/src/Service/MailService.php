<?php

namespace App\Service;

use App\Entity\Reservation;
use Symfony\Bridge\Twig\Mime\TemplatedEmail;
use Symfony\Component\Mailer\MailerInterface;
use Symfony\Component\Mime\Part\DataPart;

class MailService
{
    public function __construct(
        private MailerInterface $mailer,
        private PdfService $pdfService,
        private QrCodeService $qrService,
        private string $fromAddress = 'no-reply@souhail-events.local'
    ) {}

    public function sendTicketConfirmation(Reservation $reservation): void
    {
        $payload = $this->qrService->buildPayload($reservation->getId());
        $qrPng   = $this->qrService->generatePng($payload, 300);
        $pdf     = $this->pdfService->generateTicket($reservation, $qrPng);

        $email = (new TemplatedEmail())
            ->from($this->fromAddress)
            ->to($reservation->getUser()->getEmail())
            ->subject('Confirmation de votre reservation - ' . $reservation->getEvenement()->getTitre())
            ->htmlTemplate('emails/confirmation.html.twig')
            ->context([
                'reservation' => $reservation,
                'qr_base64'   => 'data:image/png;base64,' . base64_encode($qrPng),
            ])
            ->attach($pdf, 'billet_' . $reservation->getId() . '.pdf', 'application/pdf')
            ->attach($qrPng, 'qr_' . $reservation->getId() . '.png', 'image/png');

        $this->mailer->send($email);
    }
}
