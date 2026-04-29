<?php

namespace App\Controller\Admin;

use App\Entity\User;
use App\Form\ClientType;
use App\Repository\UserRepository;
use Doctrine\ORM\EntityManagerInterface;
use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\Request;
use Symfony\Component\HttpFoundation\Response;
use Symfony\Component\PasswordHasher\Hasher\UserPasswordHasherInterface;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Component\Security\Http\Attribute\IsGranted;

#[IsGranted('ROLE_ADMIN')]
#[Route('/admin/clients')]
class ClientController extends AbstractController
{
    #[Route('', name: 'admin_clients')]
    public function list(Request $request, UserRepository $repo): Response
    {
        $q = trim((string) $request->query->get('q', ''));
        $clients = $q ? $repo->searchClients($q) : $repo->findBy(['role' => 'CLIENT'], ['createdAt' => 'DESC']);
        return $this->render('admin/client/list.html.twig', ['clients' => $clients, 'q' => $q]);
    }

    #[Route('/nouveau', name: 'admin_client_new')]
    public function new(Request $request, EntityManagerInterface $em, UserPasswordHasherInterface $hasher): Response
    {
        $user = new User();
        $user->setRole('CLIENT');
        $form = $this->createForm(ClientType::class, $user, ['require_password' => true]);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            $plain = $form->get('plainPassword')->getData();
            $user->setPasswordHash($hasher->hashPassword($user, $plain));
            $em->persist($user);
            $em->flush();
            $this->addFlash('success', 'Client cree.');
            return $this->redirectToRoute('admin_clients');
        }
        return $this->render('admin/client/form.html.twig', ['form' => $form, 'client' => $user, 'editing' => false]);
    }

    #[Route('/{id}/editer', name: 'admin_client_edit', requirements: ['id' => '\d+'])]
    public function edit(User $user, Request $request, EntityManagerInterface $em, UserPasswordHasherInterface $hasher): Response
    {
        $form = $this->createForm(ClientType::class, $user);
        $form->handleRequest($request);

        if ($form->isSubmitted() && $form->isValid()) {
            $plain = $form->get('plainPassword')->getData();
            if ($plain) {
                $user->setPasswordHash($hasher->hashPassword($user, $plain));
            }
            $em->flush();
            $this->addFlash('success', 'Client mis a jour.');
            return $this->redirectToRoute('admin_clients');
        }
        return $this->render('admin/client/form.html.twig', ['form' => $form, 'client' => $user, 'editing' => true]);
    }

    #[Route('/{id}/supprimer', name: 'admin_client_delete', methods: ['POST'], requirements: ['id' => '\d+'])]
    public function delete(User $user, EntityManagerInterface $em): Response
    {
        if ($user->getRole() === 'CLIENT') {
            $em->remove($user);
            $em->flush();
            $this->addFlash('success', 'Client supprime.');
        }
        return $this->redirectToRoute('admin_clients');
    }
}
