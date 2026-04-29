<?php

namespace App\Repository;

use App\Entity\Reservation;
use App\Entity\User;
use Doctrine\Bundle\DoctrineBundle\Repository\ServiceEntityRepository;
use Doctrine\Persistence\ManagerRegistry;

/**
 * @extends ServiceEntityRepository<Reservation>
 */
class ReservationRepository extends ServiceEntityRepository
{
    public function __construct(ManagerRegistry $registry)
    {
        parent::__construct($registry, Reservation::class);
    }

    /** Jointure CRUD : reservation + user + evenement, comme JavaFX ReservationDAO.findAllWithUserAndEvent. */
    public function findAllWithUserAndEvent(?string $statutFilter = null): array
    {
        $qb = $this->createQueryBuilder('r')
            ->select('r', 'u', 'e')
            ->innerJoin('r.user', 'u')
            ->innerJoin('r.evenement', 'e')
            ->orderBy('r.dateReservation', 'DESC');
        if ($statutFilter && $statutFilter !== 'TOUS') {
            $qb->andWhere('r.statut = :s')->setParameter('s', $statutFilter);
        }
        return $qb->getQuery()->getResult();
    }

    public function findByUser(User $user): array
    {
        return $this->createQueryBuilder('r')
            ->innerJoin('r.evenement', 'e')->addSelect('e')
            ->andWhere('r.user = :u')->setParameter('u', $user)
            ->orderBy('r.dateReservation', 'DESC')
            ->getQuery()->getResult();
    }

    public function chiffreAffaires(): float
    {
        $res = $this->createQueryBuilder('r')
            ->select('COALESCE(SUM(r.nbPlaces * e.prix), 0) AS total')
            ->innerJoin('r.evenement', 'e')
            ->andWhere('r.statut = :s')->setParameter('s', 'PAYEE')
            ->getQuery()->getSingleScalarResult();
        return (float) $res;
    }

    public function reservationsParMois(): array
    {
        $sql = "SELECT DATE_FORMAT(date_reservation,'%Y-%m') mois, COUNT(*) nb
                FROM reservations
                WHERE date_reservation >= DATE_SUB(NOW(), INTERVAL 12 MONTH)
                GROUP BY mois ORDER BY mois";
        return $this->getEntityManager()->getConnection()->executeQuery($sql)->fetchAllAssociative();
    }

    public function top5Evenements(): array
    {
        $sql = "SELECT e.titre, COALESCE(SUM(r.nb_places),0) nb
                FROM evenements e
                LEFT JOIN reservations r ON r.evenement_id=e.id AND r.statut<>'ANNULEE'
                GROUP BY e.id, e.titre ORDER BY nb DESC LIMIT 5";
        return $this->getEntityManager()->getConnection()->executeQuery($sql)->fetchAllAssociative();
    }

    public function repartitionStatuts(): array
    {
        $sql = "SELECT statut, COUNT(*) nb FROM reservations GROUP BY statut";
        return $this->getEntityManager()->getConnection()->executeQuery($sql)->fetchAllAssociative();
    }
}
