<?php

namespace App\Controller\Admin;

use App\Repository\EvenementRepository;
use App\Repository\ReservationRepository;
use App\Repository\UserRepository;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[IsGranted('ROLE_ADMIN')]
#[Route('/admin')]
class DashboardController extends AbstractController
{
    #[Route('', name: 'admin_dashboard')]
    public function index(
        UserRepository $userRepo,
        EvenementRepository $evRepo,
        ReservationRepository $resaRepo
    ): Response {
        return $this->render('admin/dashboard.html.twig', [
            'nb_clients'      => $userRepo->countClients(),
            'nb_events'       => $evRepo->count(),
            'nb_reservations' => $resaRepo->count([]),
            'ca'              => $resaRepo->chiffreAffaires(),
            'par_mois'        => $resaRepo->reservationsParMois(),
            'top5'            => $resaRepo->top5Evenements(),
            'statuts'         => $resaRepo->repartitionStatuts(),
        ]);
    }
}
