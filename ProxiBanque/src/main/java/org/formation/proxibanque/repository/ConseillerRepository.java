package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Conseiller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConseillerRepository extends JpaRepository<Conseiller, Long> {

    List<Conseiller> findByAgenceId(String agenceId);
}