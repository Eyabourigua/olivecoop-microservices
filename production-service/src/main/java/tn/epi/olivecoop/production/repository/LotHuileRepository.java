package tn.epi.olivecoop.production.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.epi.olivecoop.production.entity.LotHuile;
import tn.epi.olivecoop.production.entity.QualiteHuile;

import java.util.List;

public interface LotHuileRepository extends JpaRepository<LotHuile, Long> {
    boolean existsByLivraisonId(Long livraisonId);
    List<LotHuile> findByQualite(QualiteHuile qualite);
    List<LotHuile> findByAgriculteurId(Long agriculteurId);
}
