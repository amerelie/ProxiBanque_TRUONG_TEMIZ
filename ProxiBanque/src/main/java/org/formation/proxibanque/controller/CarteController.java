package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CarteDTO;
import org.formation.proxibanque.dto.CarteRequestDTO;
import org.formation.proxibanque.service.ICarteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CarteController {

    private final ICarteService carteService;

    @PostMapping("/comptes/{compteId}/cartes")
    @ResponseStatus(HttpStatus.CREATED)
    public CarteDTO associer(@PathVariable Long compteId, @Valid @RequestBody CarteRequestDTO dto) {
        return carteService.associerCarte(compteId, dto);
    }

    @PutMapping("/cartes/{id}/desactiver")
    public CarteDTO desactiver(@PathVariable Long id) {
        return carteService.desactiverCarte(id);
    }

    @GetMapping("/cartes/{id}")
    public CarteDTO get(@PathVariable Long id) {
        return carteService.getCarte(id);
    }

    @GetMapping("/clients/{clientId}/cartes")
    public List<CarteDTO> listerParClient(@PathVariable Long clientId) {
        return carteService.listerCartesClient(clientId);
    }
}