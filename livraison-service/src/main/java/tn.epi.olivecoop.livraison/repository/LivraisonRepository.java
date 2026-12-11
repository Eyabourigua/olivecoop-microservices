package tn.epi.olivecoop.livraison.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.epi.olivecoop.livraison.entity.Livraison;
import java.util.List;

public interface LivraisonRepository extends JpaRepository<Livraison, Long> {
    List<Livraison> findByAgriculteurIdOrderByDateLivraisonDesc(Long agriculteurId);
}