package tn.epi.olivecoop.agriculteur.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurRequestDTO;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurResponseDTO;
import tn.epi.olivecoop.agriculteur.service.AgriculteurService;
import java.util.List;

/** API REST (couche Présentation) : ne manipule que des DTO. */
@RestController
@RequestMapping("/api/agriculteurs")
@RequiredArgsConstructor
public class AgriculteurController {

    private final AgriculteurService service;

    @GetMapping
    public List<AgriculteurResponseDTO> findAll(@RequestParam(required = false) String region) {
        return service.findAll(region);
    }

    /** Utilisé aussi par livraison-service (OpenFeign). */
    @GetMapping("/{id}")
    public AgriculteurResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgriculteurResponseDTO create(@Valid @RequestBody AgriculteurRequestDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public AgriculteurResponseDTO update(@PathVariable Long id, @Valid @RequestBody AgriculteurRequestDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}