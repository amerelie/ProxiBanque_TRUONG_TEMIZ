package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Agence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgenceRepository extends JpaRepository<Agence, String> {
}