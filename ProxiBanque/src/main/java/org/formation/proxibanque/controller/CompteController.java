package org.formation.proxibanque.controller;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.CompteDTO;
import org.formation.proxibanque.entity.enums.TypeCompte;
import org.formation.proxibanque.service.ICompteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CompteController {

    private final ICompteService compteService;

    @PostMapping("/clients/{clientId}/comptes")
    @ResponseStatus(HttpStatus.CREATED)
    public CompteDTO ouvrir(@PathVariable Long clientId, @RequestParam TypeCompte type) {
        return compteService.ouvrirCompte(clientId, type);
    }

    @GetMapping("/clients/{clientId}/comptes")
    public List<CompteDTO> listerParClient(@PathVariable Long clientId) {
        return compteService.listerComptesClient(clientId);
    }

    @GetMapping("/comptes/{id}")
    public CompteDTO get(@PathVariable Long id) {
        return compteService.getCompte(id);
    }

    @DeleteMapping("/comptes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void fermer(@PathVariable Long id) {
        compteService.fermerCompte(id);
    }
}