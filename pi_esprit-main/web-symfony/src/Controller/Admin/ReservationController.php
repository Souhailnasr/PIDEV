<?php

namespace App\Controller\Admin;

use App\Entity\Reservation;
use App\Repository\ReservationRepository;
use App\Service\PdfService;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[IsGranted('ROLE_ADMIN')]
#[Route('/admin/reservations')]
class ReservationController extends AbstractController
{
    #[Route('', name: 'admin_reservations')]
    public function list(Request $request, ReservationRepository $repo): Response
    {
        $statut = $request->query->get('statut', 'TOUS');
        return $this->render('admin/reservation/list.html.twig', [
            'reservations' => $repo->findAllWithUserAndEvent($statut),
            'statut'       => $statut,
        ]);
    }

    #[Route('/{id}/annuler', name: 'admin_reservation_cancel', methods: ['POST'], requirements: ['id' => '\d+'])]
    public function cancel(Reservation $r, EntityManagerInterface $em): Response
    {
        $r->setStatut(Reservation::STATUT_ANNULEE);
        $em->flush();
        $this->addFlash('warning', 'Reservation annulee.');
        return $this->redirectToRoute('admin_reservations');
    }

    #[Route('/{id}/supprimer', name: 'admin_reservation_delete', methods: ['POST'], requirements: ['id' => '\d+'])]
    public function delete(Reservation $r, EntityManagerInterface $em): Response
    {
        $em->remove($r);
        $em->flush();
        $this->addFlash('success', 'Reservation supprimee.');
        return $this->redirectToRoute('admin_reservations');
    }

    #[Route('/export/pdf', name: 'admin_reservations_pdf')]
    public function exportPdf(Request $request, ReservationRepository $repo, PdfService $pdfService): Response
    {
        $statut = $request->query->get('statut', 'TOUS');
        $reservations = $repo->findAllWithUserAndEvent($statut);
        $pdf = $pdfService->generateReservationsReport($reservations);
        return new Response($pdf, 200, [
            'Content-Type'        => 'application/pdf',
            'Content-Disposition' => 'attachment; filename="reservations.pdf"',
        ]);
    }
}
