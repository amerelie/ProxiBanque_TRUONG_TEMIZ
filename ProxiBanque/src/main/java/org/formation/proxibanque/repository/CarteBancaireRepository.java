package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.CarteBancaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarteBancaireRepository extends JpaRepository<CarteBancaire, Long> {

    boolean existsByNumero(String numero);

    List<CarteBancaire> findByClientId(Long clientId);

    List<CarteBancaire> findByCompteId(Long compteId);
}