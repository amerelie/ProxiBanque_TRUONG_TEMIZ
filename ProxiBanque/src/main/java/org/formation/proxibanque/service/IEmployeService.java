package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.ConseillerDTO;
import org.formation.proxibanque.dto.EmployeRequestDTO;
import org.formation.proxibanque.dto.GerantDTO;

import java.util.List;

public interface IEmployeService {

    GerantDTO creerGerant(EmployeRequestDTO dto);

    List<GerantDTO> listerGerants();

    void supprimerGerant(Long gerantId);

    ConseillerDTO creerConseiller(EmployeRequestDTO dto);

    ConseillerDTO getConseiller(Long conseillerId);

    List<ConseillerDTO> listerConseillers();

    void supprimerConseiller(Long conseillerId);

    ConseillerDTO affecterClient(Long conseillerId, Long clientId);
}