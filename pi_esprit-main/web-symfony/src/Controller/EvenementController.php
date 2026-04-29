<?php

namespace App\Controller;

use App\Repository\EvenementRepository;
use Knp\Component\Pager\PaginatorInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;

class EvenementController extends AbstractController
{
    #[Route('/evenements', name: 'app_evenements_list')]
    public function list(Request $request, EvenementRepository $repo, PaginatorInterface $paginator): Response
    {
        $keyword  = trim((string) $request->query->get('q', ''));
        $fromStr  = $request->query->get('from');
        $priceMax = $request->query->get('price_max');

        $from = null;
        if ($fromStr) {
            try { $from = new \DateTime($fromStr); } catch (\Exception) { $from = null; }
        }
        $priceMaxFloat = is_numeric($priceMax) ? (float) $priceMax : null;

        $qb = $repo->queryUpcomingFiltered($keyword ?: null, $from, $priceMaxFloat);

        $pagination = $paginator->paginate(
            $qb,
            $request->query->getInt('page', 1),
            9
        );

        return $this->render('evenement/list.html.twig', [
            'pagination' => $pagination,
            'keyword'    => $keyword,
            'from'       => $fromStr,
            'price_max'  => $priceMax,
        ]);
    }

    #[Route('/evenements/{id}', name: 'app_evenement_detail', requirements: ['id' => '\d+'])]
    public function detail(int $id, EvenementRepository $repo): Response
    {
        $event = $repo->find($id);
        if (!$event) {
            throw $this->createNotFoundException('Evenement introuvable');
        }
        return $this->render('evenement/detail.html.twig', [
            'event' => $event,
        ]);
    }
}
