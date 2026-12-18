package org.formation.proxibanque.repository;

import jakarta.persistence.LockModeType;
import org.formation.proxibanque.entity.Compte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CompteRepository extends JpaRepository<Compte, Long> {

    boolean existsByNumeroCompte(String numeroCompte);

    List<Compte> findByClientId(Long clientId);

    /** Verrouille la ligne jusqu'à la fin de la transaction (SELECT ... FOR UPDATE). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Compte c where c.id = :id")
    Optional<Compte> findByIdForUpdate(@Param("id") Long id);
}