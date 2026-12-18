package org.formation.proxibanque.repository;

import org.formation.proxibanque.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientRepository extends JpaRepository<Client, Long> {

    long countByConseillerId(Long conseillerId);

    List<Client> findByConseillerId(Long conseillerId);
}