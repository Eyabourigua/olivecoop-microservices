package tn.epi.olivecoop.production.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.production.dto.LotHuileRequestDTO;
import tn.epi.olivecoop.production.dto.LotHuileResponseDTO;
import tn.epi.olivecoop.production.entity.QualiteHuile;
import tn.epi.olivecoop.production.service.LotHuileService;

import java.util.List;

/** API REST des lots d'huile. Via la Gateway : /production-service/api/lots */
@RestController
@RequestMapping("/api/lots")
@RequiredArgsConstructor
public class LotHuileController {

    private final LotHuileService service;

    @GetMapping
    public List<LotHuileResponseDTO> findAll(@RequestParam(required = false) QualiteHuile qualite) {
        return service.findAll(qualite);
    }

    @GetMapping("/{id}")
    public LotHuileResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Enregistre le résultat de la trituration d'une livraison. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LotHuileResponseDTO triturer(@Valid @RequestBody LotHuileRequestDTO dto) {
        return service.triturer(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
