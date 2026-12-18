package org.formation.proxibanque.service;

import org.formation.proxibanque.dto.CarteDTO;
import org.formation.proxibanque.dto.CarteRequestDTO;

import java.util.List;

public interface ICarteService {

    /** Associe une nouvelle carte à un compte courant. */
    CarteDTO associerCarte(Long compteId, CarteRequestDTO dto);

    CarteDTO desactiverCarte(Long carteId);

    CarteDTO getCarte(Long carteId);

    List<CarteDTO> listerCartesClient(Long clientId);
}