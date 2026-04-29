<?php

namespace App\Controller\Admin;

use App\Entity\Evenement;
use App\Form\EvenementType;
use App\Repository\EvenementRepository;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\File\Exception\FileException;
use Symfony\Component\HttpFoundation\File\UploadedFile;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;
use Symfony\Component\String\Slugger\SluggerInterface;

#[IsGranted('ROLE_ADMIN')]
#[Route('/admin/evenements')]
class EvenementController extends AbstractController
{
    public function __construct(private SluggerInterface $slugger) {}

    #[Route('', name: 'admin_evenements')]
    public function list(EvenementRepository $repo): Response
    {
        return $this->render('admin/evenement/list.html.twig', [
            'events' => $repo->findBy([], ['dateEvent' => 'DESC']),
        ]);
    }

    #[Route('/nouveau', name: 'admin_evenement_new')]
    public function new(Request $request, EntityManagerInterface $em): Response
    {
        return $this->handleForm($request, $em, new Evenement(), false);
    }

    #[Route('/{id}/editer', name: 'admin_evenement_edit', requirements: ['id' => '\d+'])]
    public function edit(Evenement $event, Request $request, EntityManagerInterface $em): Response
    {
        return $this->handleForm($request, $em, $event, true);
    }

    #[Route('/{id}/supprimer', name: 'admin_evenement_delete', methods: ['POST'], requirements: ['id' => '\d+'])]
    public function delete(Evenement $event, EntityManagerInterface $em): Response
    {
        $em->remove($event);
        $em->flush();
        $this->addFlash('success', 'Evenement supprime.');
        return $this->redirectToRoute('admin_evenements');
    }

    private function handleForm(Request $request, EntityManagerInterface $em, Evenement $event, bool $editing): Response
    {
        $form = $this->createForm(EvenementType::class, $event);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            /** @var UploadedFile|null $file */
            $file = $form->get('imageFile')->getData();
            if ($file) {
                $safe = $this->slugger->slug(pathinfo($file->getClientOriginalName(), PATHINFO_FILENAME));
                $name = $safe . '-' . uniqid() . '.' . $file->guessExtension();
                try {
                    $file->move($this->getParameter('kernel.project_dir') . '/public/uploads/events', $name);
                    $event->setImagePath($name);
                } catch (FileException $e) {
                    $this->addFlash('danger', 'Upload echec : ' . $e->getMessage());
                }
            }
            $em->persist($event);
            $em->flush();
            $this->addFlash('success', 'Evenement enregistre.');
            return $this->redirectToRoute('admin_evenements');
        }
        return $this->render('admin/evenement/form.html.twig', [
            'form' => $form, 'event' => $event, 'editing' => $editing,
        ]);
    }
}
