package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ClientDTO;
import org.formation.proxibanque.dto.ClientRequestDTO;
import org.formation.proxibanque.service.IClientService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService clientService;

    @PostMapping("/conseillers/{conseillerId}/clients")
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDTO creer(@PathVariable Long conseillerId, @Valid @RequestBody ClientRequestDTO dto) {
        return clientService.creerClient(conseillerId, dto);
    }

    @GetMapping("/conseillers/{conseillerId}/clients")
    public List<ClientDTO> listerParConseiller(@PathVariable Long conseillerId) {
        return clientService.listerClientsConseiller(conseillerId);
    }

    @GetMapping("/clients/{id}")
    public ClientDTO get(@PathVariable Long id) {
        return clientService.getClient(id);
    }

    @PutMapping("/clients/{id}")
    public ClientDTO modifier(@PathVariable Long id, @Valid @RequestBody ClientRequestDTO dto) {
        return clientService.modifierClient(id, dto);
    }

    @DeleteMapping("/clients/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        clientService.supprimerClient(id);
    }
}