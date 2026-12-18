package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.ConseillerDTO;
import org.formation.proxibanque.dto.EmployeRequestDTO;
import org.formation.proxibanque.service.IEmployeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conseillers")
@RequiredArgsConstructor
public class ConseillerController {

    private final IEmployeService employeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConseillerDTO creer(@Valid @RequestBody EmployeRequestDTO dto) {
        return employeService.creerConseiller(dto);
    }

    @GetMapping
    public List<ConseillerDTO> lister() {
        return employeService.listerConseillers();
    }

    @GetMapping("/{id}")
    public ConseillerDTO get(@PathVariable Long id) {
        return employeService.getConseiller(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        employeService.supprimerConseiller(id);
    }

    @PutMapping("/{id}/clients/{clientId}")
    public ConseillerDTO affecterClient(@PathVariable Long id, @PathVariable Long clientId) {
        return employeService.affecterClient(id, clientId);
    }
}