<?php

namespace App\Repository;

use App\Entity\Evenement;
use Doctrine\Bundle\DoctrineBundle\Repository\ServiceEntityRepository;
use Doctrine\ORM\QueryBuilder;
use Doctrine\Persistence\ManagerRegistry;

/**
 * @extends ServiceEntityRepository<Evenement>
 */
class EvenementRepository extends ServiceEntityRepository
{
    public function __construct(ManagerRegistry $registry)
    {
        parent::__construct($registry, Evenement::class);
    }

    public function queryUpcomingFiltered(?string $keyword, ?\DateTime $from, ?float $priceMax): QueryBuilder
    {
        $qb = $this->createQueryBuilder('e')
            ->andWhere('e.dateEvent >= :now')->setParameter('now', new \DateTime())
            ->orderBy('e.dateEvent', 'ASC');

        if ($keyword) {
            $qb->andWhere('e.titre LIKE :k OR e.lieu LIKE :k')
               ->setParameter('k', '%'.$keyword.'%');
        }
        if ($from) {
            $qb->andWhere('e.dateEvent >= :from')->setParameter('from', $from);
        }
        if ($priceMax !== null) {
            $qb->andWhere('e.prix <= :pmax')->setParameter('pmax', $priceMax);
        }
        return $qb;
    }

    public function count(array $criteria = []): int
    {
        return (int) $this->createQueryBuilder('e')
            ->select('COUNT(e.id)')
            ->getQuery()->getSingleScalarResult();
    }
}
