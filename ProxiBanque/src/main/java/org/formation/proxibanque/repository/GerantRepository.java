package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Gerant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GerantRepository extends JpaRepository<Gerant, Long> {
}