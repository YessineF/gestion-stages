package tn.iit.stages.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.Compte;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.RoleCompte;
import tn.iit.stages.exception.AccesInterditException;
import tn.iit.stages.repository.CompteRepository;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EtudiantRepository;

@Service
@Transactional
public class CompteService {

    private final CompteRepository comptes;
    private final EtudiantRepository etudiants;
    private final EnseignantRepository enseignants;
    private final PasswordEncoder passwordEncoder;

    public CompteService(CompteRepository comptes, EtudiantRepository etudiants,
            EnseignantRepository enseignants, PasswordEncoder passwordEncoder) {
        this.comptes = comptes;
        this.etudiants = etudiants;
        this.enseignants = enseignants;
        this.passwordEncoder = passwordEncoder;
    }

    public Compte inscrire(String email, String password) {
        String normalizedEmail = normaliser(email);
        validerMotDePasse(password);
        if (comptes.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalStateException("Un compte existe déjà pour cette adresse e-mail");
        }

        Etudiant etudiant = etudiants.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        Enseignant enseignant = enseignants.findByEmailIgnoreCase(normalizedEmail).orElse(null);
        if ((etudiant == null) == (enseignant == null)) {
            throw new AccesInterditException(
                    "Cette adresse ne correspond pas à un profil étudiant ou enseignant disponible");
        }

        Compte compte = new Compte();
        compte.setEmail(normalizedEmail);
        compte.setMotDePasse(passwordEncoder.encode(password));
        if (etudiant != null) {
            compte.setRole(RoleCompte.ETUDIANT);
            compte.setEtudiant(etudiant);
        } else {
            compte.setRole(RoleCompte.ENSEIGNANT);
            compte.setEnseignant(enseignant);
        }
        return comptes.save(compte);
    }

    public Compte creerPourEtudiant(Etudiant etudiant, String password) {
        return creerPourProfil(etudiant.getEmail(), password, RoleCompte.ETUDIANT, etudiant, null);
    }

    public Compte creerPourEnseignant(Enseignant enseignant, String password) {
        return creerPourProfil(enseignant.getEmail(), password, RoleCompte.ENSEIGNANT, null, enseignant);
    }

    public void provisionnerAdministrateur(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("ADMIN_EMAIL et ADMIN_PASSWORD doivent être configurés");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("ADMIN_PASSWORD ne peut pas dépasser 72 octets");
        }
        String normalizedEmail = normaliser(email);
        if (etudiants.findByEmailIgnoreCase(normalizedEmail).isPresent()
                || enseignants.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalStateException("L'adresse ADMIN_EMAIL doit être réservée à l'administrateur");
        }
        Compte compte = comptes.findByEmailIgnoreCase(normalizedEmail).orElseGet(Compte::new);
        if (compte.getRole() != null && compte.getRole() != RoleCompte.ADMIN) {
            throw new IllegalStateException("L'adresse ADMIN_EMAIL appartient déjà à un profil");
        }
        compte.setEmail(normalizedEmail);
        compte.setRole(RoleCompte.ADMIN);
        compte.setEtudiant(null);
        compte.setEnseignant(null);
        compte.setMotDePasse(passwordEncoder.encode(password));
        comptes.save(compte);
    }

    private String normaliser(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Compte creerPourProfil(String email, String password, RoleCompte role,
            Etudiant etudiant, Enseignant enseignant) {
        validerMotDePasse(password);
        String normalizedEmail = normaliser(email);
        if (comptes.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            throw new IllegalStateException("Un compte existe déjà pour cette adresse e-mail");
        }

        Compte compte = new Compte();
        compte.setEmail(normalizedEmail);
        compte.setMotDePasse(passwordEncoder.encode(password));
        compte.setRole(role);
        compte.setEtudiant(etudiant);
        compte.setEnseignant(enseignant);
        return comptes.save(compte);
    }

    private void validerMotDePasse(String password) {
        if (password == null || password.isBlank() || password.length() < 10) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 10 caractères");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas dépasser 72 octets");
        }
    }
}
