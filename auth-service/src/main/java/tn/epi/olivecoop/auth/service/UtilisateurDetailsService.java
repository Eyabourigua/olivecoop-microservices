package tn.epi.olivecoop.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import tn.epi.olivecoop.auth.entity.Utilisateur;
import tn.epi.olivecoop.auth.repository.UtilisateurRepository;

/**
 * Pont entre notre entité {@link Utilisateur} et Spring Security :
 * l'AuthenticationManager l'utilise pendant le sign in pour charger l'utilisateur
 * puis comparer le mot de passe saisi avec l'empreinte BCrypt stockée.
 */
@Service
@RequiredArgsConstructor
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        Utilisateur u = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + username));
        return User.withUsername(u.getUsername())
                .password(u.getPassword())
                .disabled(!u.isEnabled())
                .authorities(u.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).toList())
                .build();
    }
}
