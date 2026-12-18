package org.formation.proxibanque.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.formation.proxibanque.dto.EmployeRequestDTO;
import org.formation.proxibanque.dto.GerantDTO;
import org.formation.proxibanque.service.IEmployeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gerants")
@RequiredArgsConstructor
public class GerantController {

    private final IEmployeService employeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GerantDTO creer(@Valid @RequestBody EmployeRequestDTO dto) {
        return employeService.creerGerant(dto);
    }

    @GetMapping
    public List<GerantDTO> lister() {
        return employeService.listerGerants();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        employeService.supprimerGerant(id);
    }
}