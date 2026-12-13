package tn.epi.olivecoop.production.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/** Client OpenFeign vers livraison-service (communication synchrone). */
@FeignClient(name = "livraison-service")
public interface LivraisonClient {

    /** Vérifie que la livraison existe et récupère son poids et son agriculteur. */
    @GetMapping("/api/livraisons/{id}")
    LivraisonDTO findById(@PathVariable("id") Long id);

    /** Marque la livraison comme triturée une fois le lot d'huile créé. */
    @PatchMapping("/api/livraisons/{id}/statut")
    LivraisonDTO changerStatut(@PathVariable("id") Long id, @RequestParam("statut") String statut);
}
