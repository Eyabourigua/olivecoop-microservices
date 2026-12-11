package tn.epi.olivecoop.livraison.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.epi.olivecoop.livraison.dto.LivraisonRequestDTO;
import tn.epi.olivecoop.livraison.dto.LivraisonResponseDTO;
import tn.epi.olivecoop.livraison.entity.StatutLivraison;
import tn.epi.olivecoop.livraison.service.LivraisonService;
import java.util.List;

/** API REST des livraisons. Via la Gateway : /livraison-service/api/livraisons */
@RestController
@RequestMapping("/api/livraisons")
@RequiredArgsConstructor
public class LivraisonController {

    private final LivraisonService service;

    @GetMapping
    public List<LivraisonResponseDTO> findAll(@RequestParam(required = false) Long agriculteurId) {
        return service.findAll(agriculteurId);
    }

    @GetMapping("/{id}")
    public LivraisonResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivraisonResponseDTO create(@Valid @RequestBody LivraisonRequestDTO dto) {
        return service.create(dto);
    }

    /** Ex : PATCH /api/livraisons/1/statut?statut=TRITUREE */
    @PatchMapping("/{id}/statut")
    public LivraisonResponseDTO changerStatut(@PathVariable Long id, @RequestParam StatutLivraison statut) {
        return service.changerStatut(id, statut);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}