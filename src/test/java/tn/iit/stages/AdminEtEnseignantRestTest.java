package tn.iit.stages;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.*;
import tn.iit.stages.repository.*;

@SpringBootTest
@Transactional
class AdminEtEnseignantRestTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private ReunionRepository reunionRepository;

    @Autowired
    private EtapeStageRepository etapeRepository;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void invalideUnEtudiantAvecUnMessageLisible() throws Exception {
        mockMvc.perform(withCsrf(post("/api/admin/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","email":"pas-un-email","classe":""}
                                """)
                        .with(user("admin").roles("ADMIN"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void signaleUnEmailDupliqueCommeConflit() throws Exception {
        etudiantRepository.save(etudiant("email-duplique@test.tn", null));

        mockMvc.perform(withCsrf(post("/api/admin/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Autre étudiant","email":"email-duplique@test.tn","classe":"GL3",
                                 "motDePasse":"MotDePasseTest2026"}
                                """)
                        .with(user("admin").roles("ADMIN"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void creerUnEtudiantEtUnEnseignantAvecDesMotsDePasseHaches() throws Exception {
        mockMvc.perform(withCsrf(post("/api/admin/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Nouvel étudiant","email":"nouveau-etudiant@test.tn",
                                 "classe":"GL3","motDePasse":"MotDePasseEtudiant2026"}
                                """)
                        .with(user("admin").roles("ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        mockMvc.perform(withCsrf(post("/api/admin/enseignants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Nouvel enseignant","email":"nouvel-enseignant@test.tn",
                                 "motDePasse":"MotDePasseEnseignant2026"}
                                """)
                        .with(user("admin").roles("ADMIN"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.motDePasse").doesNotExist());

        var compteEtudiant = compteRepository.findByEmailIgnoreCase("nouveau-etudiant@test.tn").orElseThrow();
        var compteEnseignant = compteRepository.findByEmailIgnoreCase("nouvel-enseignant@test.tn").orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches("MotDePasseEtudiant2026", compteEtudiant.getMotDePasse()));
        org.junit.jupiter.api.Assertions.assertTrue(
                passwordEncoder.matches("MotDePasseEnseignant2026", compteEnseignant.getMotDePasse()));

        mockMvc.perform(withCsrf(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"nouvel-enseignant@test.tn",
                                 "motDePasse":"MotDePasseEnseignant2026"}
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ENSEIGNANT"));
    }

    @Test
    void modifierUnEtudiantConserveSonEncadrant() throws Exception {
        Enseignant encadrant = enseignantRepository.save(enseignant("encadrant-preserve@test.tn"));
        Etudiant etudiant = etudiantRepository.save(etudiant("etu-preserve@test.tn", encadrant));

        mockMvc.perform(withCsrf(put("/api/admin/etudiants/{id}", etudiant.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Étudiant modifié","email":"etu-preserve@test.tn","classe":"GL3"}
                                """)
                        .with(user("admin").roles("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encadrantId").value(encadrant.getId()))
                .andExpect(jsonPath("$.nom").value("Étudiant modifié"));
    }

    @Test
    void refuseLeStageDunAutreEnseignant() throws Exception {
        Enseignant encadrant = enseignantRepository.save(enseignant("owner@test.tn"));
        Enseignant autre = enseignantRepository.save(enseignant("other@test.tn"));
        Etudiant etudiant = etudiantRepository.save(etudiant("owned-student@test.tn", encadrant));
        Stage stage = stageRepository.save(stage(etudiant));

        mockMvc.perform(get("/api/enseignants/{enseignantId}/stages/{stageId}",
                        autre.getId(), stage.getId()).with(user(principal(encadrant))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void refuseUneReunionEtUneEtapeDunAutreStage() throws Exception {
        Enseignant encadrant = enseignantRepository.save(enseignant("stage-owner@test.tn"));
        Etudiant etudiantEncadre = etudiantRepository.save(etudiant("stage-owner-student@test.tn", encadrant));
        Etudiant autreEtudiant = etudiantRepository.save(etudiant("other-stage-student@test.tn", null));
        Stage stageEncadre = stageRepository.save(stage(etudiantEncadre));
        Stage autreStage = stageRepository.save(stage(autreEtudiant));

        Reunion reunion = new Reunion();
        reunion.setDate(LocalDate.of(2027, 3, 1));
        reunion.setCompteRendu("Compte rendu de test");
        reunion.setStage(autreStage);
        reunion = reunionRepository.save(reunion);

        EtapeStage etape = new EtapeStage();
        etape.setTitre("Étape d'un autre stage");
        etape.setStatut(StatutEtape.DECLAREE);
        etape.setStage(autreStage);
        etape = etapeRepository.save(etape);

        mockMvc.perform(withCsrf(put("/api/enseignants/{enseignantId}/stages/{stageId}/reunions/{reunionId}",
                        encadrant.getId(), stageEncadre.getId(), reunion.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"date":"2027-03-02","compteRendu":"Modification"}
                                """)
                        .with(user(principal(encadrant)))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(withCsrf(put("/api/enseignants/{enseignantId}/stages/{stageId}/etapes/{etapeId}/valider",
                        encadrant.getId(), stageEncadre.getId(), etape.getId())
                        .with(user(principal(encadrant)))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void refuseAUnEtudiantLeStageDunAutreProfil() throws Exception {
        Etudiant connecte = etudiantRepository.save(etudiant("connecte@test.tn", null));
        Etudiant autre = etudiantRepository.save(etudiant("autre-etudiant@test.tn", null));
        Compte compte = new Compte();
        compte.setEmail(connecte.getEmail());
        compte.setMotDePasse("unused");
        compte.setRole(RoleCompte.ETUDIANT);
        compte.setEtudiant(connecte);

        mockMvc.perform(get("/api/etudiants/{id}/stage", autre.getId())
                        .with(user(new tn.iit.stages.security.ComptePrincipal(compte))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private Enseignant enseignant(String email) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant de test");
        enseignant.setEmail(email);
        return enseignant;
    }

    private tn.iit.stages.security.ComptePrincipal principal(Enseignant enseignant) {
        Compte compte = new Compte();
        compte.setEmail(enseignant.getEmail());
        compte.setMotDePasse("unused");
        compte.setRole(RoleCompte.ENSEIGNANT);
        compte.setEnseignant(enseignant);
        return new tn.iit.stages.security.ComptePrincipal(compte);
    }

    private MockHttpServletRequestBuilder withCsrf(MockHttpServletRequestBuilder request)
            throws Exception {
        var result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = result.getResponse().getCookie("XSRF-TOKEN");
        if (cookie == null) {
            throw new AssertionError("Le endpoint CSRF doit renvoyer le cookie XSRF-TOKEN");
        }
        return request.cookie(cookie).header("X-XSRF-TOKEN", cookie.getValue());
    }

    private Etudiant etudiant(String email, Enseignant encadrant) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Étudiant de test");
        etudiant.setEmail(email);
        etudiant.setClasse("GL3");
        etudiant.setEncadrant(encadrant);
        return etudiant;
    }

    private Stage stage(Etudiant etudiant) {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise de test");
        entreprise = entrepriseRepository.save(entreprise);

        Stage stage = new Stage();
        stage.setSujet("Stage de test");
        stage.setDateDebut(LocalDate.of(2027, 2, 1));
        stage.setDateFin(LocalDate.of(2027, 6, 1));
        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
        return stage;
    }
}
