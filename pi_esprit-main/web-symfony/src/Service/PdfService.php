<?php

namespace App\Service;

use App\Entity\Reservation;
use Dompdf\Dompdf;
use Dompdf\Options;
use Twig\Environment;

class PdfService
{
    public function __construct(private Environment $twig) {}

    public function generateTicket(Reservation $reservation, string $qrPngBytes): string
    {
        $qrBase64 = 'data:image/png;base64,' . base64_encode($qrPngBytes);
        $html = $this->twig->render('pdf/ticket.html.twig', [
            'reservation' => $reservation,
            'qr_base64'   => $qrBase64,
        ]);
        return $this->renderPdf($html);
    }

    public function generateReservationsReport(array $reservations): string
    {
        $html = $this->twig->render('pdf/reservations_report.html.twig', [
            'reservations' => $reservations,
            'date'         => new \DateTime(),
        ]);
        return $this->renderPdf($html);
    }

    private function renderPdf(string $html): string
    {
        $options = new Options();
        $options->set('defaultFont', 'DejaVu Sans');
        $options->set('isRemoteEnabled', true);
        $dompdf = new Dompdf($options);
        $dompdf->loadHtml($html);
        $dompdf->setPaper('A4', 'portrait');
        $dompdf->render();
        return $dompdf->output();
    }
}
