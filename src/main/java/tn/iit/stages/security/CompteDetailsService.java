package tn.iit.stages.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import tn.iit.stages.repository.CompteRepository;

@Service
public class CompteDetailsService implements UserDetailsService {

    private final CompteRepository comptes;

    public CompteDetailsService(CompteRepository comptes) {
        this.comptes = comptes;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return comptes.findByEmailIgnoreCase(email.trim())
                .map(ComptePrincipal::new)
                .orElseThrow(() -> new UsernameNotFoundException("Identifiants invalides"));
    }
}
