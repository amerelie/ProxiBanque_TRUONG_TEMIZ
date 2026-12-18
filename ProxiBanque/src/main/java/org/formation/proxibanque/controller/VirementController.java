package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.VirementDTO;
import org.formation.proxibanque.dto.VirementRequestDTO;
import org.formation.proxibanque.service.IVirementService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VirementController {

    private final IVirementService virementService;

    @PostMapping("/virements")
    @ResponseStatus(HttpStatus.CREATED)
    public VirementDTO effectuer(@Valid @RequestBody VirementRequestDTO dto) {
        return virementService.effectuerVirement(dto);
    }

    @GetMapping("/comptes/{compteId}/virements")
    public List<VirementDTO> historiqueCompte(@PathVariable Long compteId) {
        return virementService.historiqueCompte(compteId);
    }

    @GetMapping("/clients/{clientId}/virements")
    public List<VirementDTO> historiqueClient(@PathVariable Long clientId) {
        return virementService.historiqueClient(clientId);
    }
}