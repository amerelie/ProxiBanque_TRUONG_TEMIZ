package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Virement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, Long> {

    List<Virement> findByCompteDebitIdOrCompteCreditIdOrderByDateDesc(Long compteDebitId, Long compteCreditId);

    @Query("""
            select v from Virement v
            left join v.compteDebit d
            left join v.compteCredit c
            where d.client.id = :clientId or c.client.id = :clientId
            order by v.date desc
            """)
    List<Virement> findByClientId(@Param("clientId") Long clientId);
}