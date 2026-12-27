package tn.iit.stages.security;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.RoleCompte;

public final class ComptePrincipal implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String email;
    private final String motDePasse;
    private final RoleCompte role;
    private final Long profilId;
    private final String nom;

    public ComptePrincipal(Compte compte) {
        this.email = compte.getEmail();
        this.motDePasse = compte.getMotDePasse();
        this.role = compte.getRole();
        this.profilId = compte.getRole() == RoleCompte.ETUDIANT
                ? compte.getEtudiant().getId()
                : compte.getRole() == RoleCompte.ENSEIGNANT ? compte.getEnseignant().getId() : compte.getId();
        this.nom = compte.getRole() == RoleCompte.ETUDIANT
                ? compte.getEtudiant().getNom()
                : compte.getRole() == RoleCompte.ENSEIGNANT ? compte.getEnseignant().getNom() : "Administrateur";
    }

    public String getEmail() { return email; }
    public RoleCompte getRoleCompte() { return role; }
    public Long getProfilId() { return profilId; }
    public String getNom() { return nom; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
    @Override public String getPassword() { return motDePasse; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
