package org.formation.proxibanque.controller;

import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.AgenceDTO;
import org.formation.proxibanque.service.IAgenceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO creer() {
        return agenceService.creerAgence();
    }

    @GetMapping
    public List<AgenceDTO> lister() {
        return agenceService.listerAgences();
    }

    @GetMapping("/{id}")
    public AgenceDTO get(@PathVariable String id) {
        return agenceService.getAgence(id);
    }

    @PutMapping("/{id}/gerant/{gerantId}")
    public AgenceDTO affecterGerant(@PathVariable String id, @PathVariable Long gerantId) {
        return agenceService.affecterGerant(id, gerantId);
    }

    @PutMapping("/{id}/conseillers/{conseillerId}")
    public AgenceDTO affecterConseiller(@PathVariable String id, @PathVariable Long conseillerId) {
        return agenceService.affecterConseiller(id, conseillerId);
    }
}