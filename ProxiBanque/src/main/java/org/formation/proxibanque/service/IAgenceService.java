package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.AgenceDTO;

import java.util.List;

public interface IAgenceService {

    AgenceDTO creerAgence();

    AgenceDTO getAgence(String agenceId);

    List<AgenceDTO> listerAgences();

    AgenceDTO affecterGerant(String agenceId, Long gerantId);

    AgenceDTO affecterConseiller(String agenceId, Long conseillerId);
}