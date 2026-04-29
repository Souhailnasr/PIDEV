<?php

namespace App\Entity;

use App\Repository\ReservationRepository;
use Doctrine\DBAL\Types\Types;
use Doctrine\ORM\Mapping as ORM;
use Symfony\Component\Validator\Constraints as Assert;

#[ORM\Entity(repositoryClass: ReservationRepository::class)]
#[ORM\Table(name: 'reservations')]
class Reservation
{
    public const STATUT_EN_ATTENTE = 'EN_ATTENTE';
    public const STATUT_PAYEE      = 'PAYEE';
    public const STATUT_ANNULEE    = 'ANNULEE';

    #[ORM\Id]
    #[ORM\GeneratedValue]
    #[ORM\Column(type: Types::INTEGER)]
    private ?int $id = null;

    #[ORM\ManyToOne(targetEntity: User::class, inversedBy: 'reservations')]
    #[ORM\JoinColumn(name: 'user_id', referencedColumnName: 'id', nullable: false, onDelete: 'CASCADE')]
    private ?User $user = null;

    #[ORM\ManyToOne(targetEntity: Evenement::class, inversedBy: 'reservations')]
    #[ORM\JoinColumn(name: 'evenement_id', referencedColumnName: 'id', nullable: false, onDelete: 'CASCADE')]
    private ?Evenement $evenement = null;

    #[ORM\Column(name: 'nb_places', type: Types::INTEGER)]
    #[Assert\Positive(message: 'Le nombre de places doit etre superieur a zero.')]
    private int $nbPlaces = 1;

    #[ORM\Column(length: 20)]
    #[Assert\Choice(choices: ['EN_ATTENTE', 'PAYEE', 'ANNULEE'])]
    private string $statut = self::STATUT_EN_ATTENTE;

    #[ORM\Column(name: 'stripe_payment_id', length: 255, nullable: true)]
    private ?string $stripePaymentId = null;

    #[ORM\Column(name: 'date_reservation', type: Types::DATETIME_MUTABLE, nullable: true)]
    private ?\DateTimeInterface $dateReservation = null;

    public function __construct()
    {
        $this->dateReservation = new \DateTime();
    }

    public function getId(): ?int { return $this->id; }

    public function getUser(): ?User { return $this->user; }
    public function setUser(?User $user): self { $this->user = $user; return $this; }

    public function getEvenement(): ?Evenement { return $this->evenement; }
    public function setEvenement(?Evenement $evenement): self { $this->evenement = $evenement; return $this; }

    public function getNbPlaces(): int { return $this->nbPlaces; }
    public function setNbPlaces(int $nbPlaces): self { $this->nbPlaces = $nbPlaces; return $this; }

    public function getStatut(): string { return $this->statut; }
    public function setStatut(string $statut): self { $this->statut = $statut; return $this; }

    public function getStripePaymentId(): ?string { return $this->stripePaymentId; }
    public function setStripePaymentId(?string $stripePaymentId): self { $this->stripePaymentId = $stripePaymentId; return $this; }

    public function getDateReservation(): ?\DateTimeInterface { return $this->dateReservation; }
    public function setDateReservation(\DateTimeInterface $dateReservation): self { $this->dateReservation = $dateReservation; return $this; }

    public function getMontantTotal(): float
    {
        return $this->nbPlaces * (float) ($this->evenement?->getPrix() ?? 0);
    }
}
