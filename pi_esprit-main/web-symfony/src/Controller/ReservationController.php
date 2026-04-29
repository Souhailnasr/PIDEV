<?php

namespace App\Controller;

use App\Entity\Reservation;
use App\Repository\EvenementRepository;
use App\Repository\ReservationRepository;
use App\Service\MailService;
use App\Service\PdfService;
use App\Service\QrCodeService;
use App\Service\StripeService;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[IsGranted('ROLE_USER')]
class ReservationController extends AbstractController
{
    #[Route('/reservation/{id}/nouveau', name: 'app_reservation_new', methods: ['GET','POST'])]
    public function new(
        int $id,
        Request $request,
        EvenementRepository $evRepo,
        EntityManagerInterface $em,
        StripeService $stripe
    ): Response {
        $event = $evRepo->find($id);
        if (!$event) {
            throw $this->createNotFoundException();
        }

        if ($request->isMethod('POST')) {
            $nb = max(1, (int) $request->request->get('nb_places', 1));
            if ($nb > $event->getPlacesRestantes()) {
                $this->addFlash('danger', 'Plus que ' . $event->getPlacesRestantes() . ' places disponibles.');
                return $this->redirectToRoute('app_reservation_new', ['id' => $id]);
            }

            $resa = new Reservation();
            $resa->setUser($this->getUser());
            $resa->setEvenement($event);
            $resa->setNbPlaces($nb);
            $resa->setStatut(Reservation::STATUT_EN_ATTENTE);
            $em->persist($resa);
            $em->flush();

            // Gratuit -> confirmation directe
            if ((float) $event->getPrix() <= 0) {
                $resa->setStatut(Reservation::STATUT_PAYEE);
                $em->flush();
                $this->addFlash('success', 'Reservation confirmee (evenement gratuit).');
                return $this->redirectToRoute('app_mes_reservations');
            }

            if (!$stripe->isConfigured()) {
                $this->addFlash('warning', 'Paiement non configure. Reservation creee en attente.');
                return $this->redirectToRoute('app_mes_reservations');
            }

            $session = $stripe->createCheckoutSession($event, $nb, $resa->getId());
            $resa->setStripePaymentId($session->id);
            $em->flush();
            return $this->redirect($session->url);
        }

        return $this->render('reservation/new.html.twig', [
            'event' => $event,
        ]);
    }

    #[Route('/paiement/success/{id}', name: 'app_paiement_success')]
    public function success(
        int $id,
        Request $request,
        ReservationRepository $repo,
        EntityManagerInterface $em,
        StripeService $stripe,
        MailService $mail
    ): Response {
        $resa = $repo->find($id);
        if (!$resa || $resa->getUser() !== $this->getUser()) {
            throw $this->createAccessDeniedException();
        }

        $sessionId = $request->query->get('session_id');
        if ($sessionId) {
            try {
                $session = $stripe->retrieveSession($sessionId);
                if ($session->payment_status === 'paid') {
                    $resa->setStatut(Reservation::STATUT_PAYEE);
                    $resa->setStripePaymentId($session->payment_intent ?? $sessionId);
                    $em->flush();
                    try { $mail->sendTicketConfirmation($resa); } catch (\Throwable $e) { /* non bloquant */ }
                    $this->addFlash('success', 'Paiement confirme. Billet envoye par email.');
                }
            } catch (\Throwable $e) {
                $this->addFlash('warning', 'Verification Stripe echouee: ' . $e->getMessage());
            }
        }
        return $this->redirectToRoute('app_mes_reservations');
    }

    #[Route('/paiement/cancel/{id}', name: 'app_paiement_cancel')]
    public function cancel(int $id, ReservationRepository $repo, EntityManagerInterface $em): Response
    {
        $resa = $repo->find($id);
        if ($resa && $resa->getUser() === $this->getUser() && $resa->getStatut() === Reservation::STATUT_EN_ATTENTE) {
            $resa->setStatut(Reservation::STATUT_ANNULEE);
            $em->flush();
            $this->addFlash('warning', 'Paiement annule. Reservation marquee annulee.');
        }
        return $this->redirectToRoute('app_mes_reservations');
    }

    #[Route('/mes-reservations', name: 'app_mes_reservations')]
    public function mine(ReservationRepository $repo): Response
    {
        return $this->render('reservation/mine.html.twig', [
            'reservations' => $repo->findByUser($this->getUser()),
        ]);
    }

    #[Route('/mes-reservations/{id}/billet', name: 'app_reservation_pdf')]
    public function pdf(
        int $id,
        ReservationRepository $repo,
        PdfService $pdfService,
        QrCodeService $qrService
    ): Response {
        $resa = $repo->find($id);
        if (!$resa || $resa->getUser() !== $this->getUser() || $resa->getStatut() !== Reservation::STATUT_PAYEE) {
            throw $this->createAccessDeniedException();
        }
        $payload = $qrService->buildPayload($resa->getId());
        $qr = $qrService->generatePng($payload, 400);
        $pdf = $pdfService->generateTicket($resa, $qr);
        return new Response($pdf, 200, [
            'Content-Type'        => 'application/pdf',
            'Content-Disposition' => 'attachment; filename="billet_' . $resa->getId() . '.pdf"',
        ]);
    }

    #[Route('/mes-reservations/{id}/qr', name: 'app_reservation_qr')]
    public function qr(int $id, ReservationRepository $repo, QrCodeService $qrService): Response
    {
        $resa = $repo->find($id);
        if (!$resa || $resa->getUser() !== $this->getUser() || $resa->getStatut() !== Reservation::STATUT_PAYEE) {
            throw $this->createAccessDeniedException();
        }
        $payload = $qrService->buildPayload($resa->getId());
        $png = $qrService->generatePng($payload, 400);
        return new Response($png, 200, ['Content-Type' => 'image/png']);
    }

    #[Route('/mes-reservations/{id}/annuler', name: 'app_reservation_annuler', methods: ['POST'])]
    public function annuler(int $id, ReservationRepository $repo, EntityManagerInterface $em): Response
    {
        $resa = $repo->find($id);
        if (!$resa || $resa->getUser() !== $this->getUser()) {
            throw $this->createAccessDeniedException();
        }
        $resa->setStatut(Reservation::STATUT_ANNULEE);
        $em->flush();
        $this->addFlash('warning', 'Reservation annulee.');
        return $this->redirectToRoute('app_mes_reservations');
    }
}
