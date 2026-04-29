<?php

namespace App\Controller;

use App\Repository\ReservationRepository;
use App\Service\QrCodeService;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

class BilletController extends AbstractController
{
    /**
     * Page publique de validation d'un billet. Scannee depuis le QR code.
     * Verifie le token HMAC pour eviter la falsification.
     */
    #[Route('/billet/{id}/{token}', name: 'app_billet_validate', requirements: ['id' => '\d+', 'token' => '[a-f0-9]{16}'])]
    public function validate(
        int $id,
        string $token,
        ReservationRepository $repo,
        QrCodeService $qr
    ): Response {
        $valid = $qr->verifyToken($id, $token);
        $reservation = $valid ? $repo->find($id) : null;
        return $this->render('billet/validate.html.twig', [
            'valid'       => $valid && $reservation && $reservation->getStatut() === 'PAYEE',
            'reservation' => $reservation,
            'token_ok'    => $valid,
        ]);
    }
}
