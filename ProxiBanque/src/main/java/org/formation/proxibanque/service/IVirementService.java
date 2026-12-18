package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.VirementDTO;
import org.formation.proxibanque.dto.VirementRequestDTO;

import java.util.List;

public interface IVirementService {

    VirementDTO effectuerVirement(VirementRequestDTO dto);

    List<VirementDTO> historiqueCompte(Long compteId);

    List<VirementDTO> historiqueClient(Long clientId);
}