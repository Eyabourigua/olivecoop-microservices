package tn.epi.olivecoop.agriculteur.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurRequestDTO;
import tn.epi.olivecoop.agriculteur.dto.AgriculteurResponseDTO;
import tn.epi.olivecoop.agriculteur.entity.Agriculteur;
import tn.epi.olivecoop.agriculteur.exception.BusinessException;
import tn.epi.olivecoop.agriculteur.exception.ResourceNotFoundException;
import tn.epi.olivecoop.agriculteur.mapper.AgriculteurMapper;
import tn.epi.olivecoop.agriculteur.repository.AgriculteurRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AgriculteurServiceImpl implements AgriculteurService {

    private final AgriculteurRepository repository;
    private final AgriculteurMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<AgriculteurResponseDTO> findAll(String region) {
        List<Agriculteur> liste = (region == null || region.isBlank())
                ? repository.findAll()
                : repository.findByRegionContainingIgnoreCase(region);
        return liste.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AgriculteurResponseDTO findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    @Override
    public AgriculteurResponseDTO create(AgriculteurRequestDTO dto) {
        // Règle métier : un CIN = un seul adhérent
        if (repository.existsByCin(dto.cin())) {
            throw new BusinessException("Un agriculteur avec le CIN " + dto.cin() + " existe déjà");
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Override
    public AgriculteurResponseDTO update(Long id, AgriculteurRequestDTO dto) {
        Agriculteur a = getOrThrow(id);
        if (repository.existsByCinAndIdNot(dto.cin(), id)) {
            throw new BusinessException("Un autre agriculteur possède déjà le CIN " + dto.cin());
        }
        mapper.updateEntity(a, dto);
        return mapper.toResponse(a); // entité gérée par JPA : sauvegardée au commit
    }

    @Override
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Agriculteur getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agriculteur introuvable : id=" + id));
    }
}