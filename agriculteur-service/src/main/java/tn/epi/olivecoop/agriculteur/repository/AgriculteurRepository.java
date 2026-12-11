package tn.epi.olivecoop.agriculteur.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.epi.olivecoop.agriculteur.entity.Agriculteur;
import java.util.List;

public interface AgriculteurRepository extends JpaRepository<Agriculteur, Long> {
    boolean existsByCin(String cin);
    boolean existsByCinAndIdNot(String cin, Long id);
    List<Agriculteur> findByRegionContainingIgnoreCase(String region);
}