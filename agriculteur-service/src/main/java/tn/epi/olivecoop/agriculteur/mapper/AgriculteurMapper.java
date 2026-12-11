package tn.epi.olivecoop.agriculteur.mapper;

import org.springframework.stereotype.Component;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurRequestDTO;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurResponseDTO;
import tn.epi.olivecoop.agriculteur.entity.Agriculteur;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Conversion Entité <-> DTO : l'entité ne sort jamais de la couche Métier. */
@Component
public class AgriculteurMapper {

    public Agriculteur toEntity(AgriculteurRequestDTO dto) {
        Agriculteur a = new Agriculteur();
        updateEntity(a, dto);
        return a;
    }

    public void updateEntity(Agriculteur a, AgriculteurRequestDTO dto) {
        a.setCin(dto.cin());
        a.setNom(dto.nom());
        a.setPrenom(dto.prenom());
        a.setTelephone(dto.telephone());
        a.setEmail(dto.email());
        a.setRegion(dto.region());
        a.setSuperficieHa(dto.superficieHa());
        a.setNombreOliviers(dto.nombreOliviers());
        a.setDateAdhesion(dto.dateAdhesion() != null ? dto.dateAdhesion() : LocalDate.now());
        a.setActif(dto.actif() == null || dto.actif());
    }

    public AgriculteurResponseDTO toResponse(Agriculteur a) {
        BigDecimal densite = a.getSuperficieHa().signum() > 0
                ? BigDecimal.valueOf(a.getNombreOliviers()).divide(a.getSuperficieHa(), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        return new AgriculteurResponseDTO(a.getId(), a.getCin(), a.getNom(), a.getPrenom(),
                a.getPrenom() + " " + a.getNom(), a.getTelephone(), a.getEmail(), a.getRegion(),
                a.getSuperficieHa(), a.getNombreOliviers(), densite, a.getDateAdhesion(), a.isActif());
    }
}