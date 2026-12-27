package tn.iit.stages;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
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

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void invalideUnEtudiantAvecUnMessageLisible() throws Exception {
        mockMvc.perform(post("/api/admin/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"","email":"pas-un-email","classe":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void signaleUnEmailDupliqueCommeConflit() throws Exception {
        etudiantRepository.save(etudiant("email-duplique@test.tn", null));

        mockMvc.perform(post("/api/admin/etudiants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Autre étudiant","email":"email-duplique@test.tn","classe":"GL3"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void modifierUnEtudiantConserveSonEncadrant() throws Exception {
        Enseignant encadrant = enseignantRepository.save(enseignant("encadrant-preserve@test.tn"));
        Etudiant etudiant = etudiantRepository.save(etudiant("etu-preserve@test.tn", encadrant));

        mockMvc.perform(put("/api/admin/etudiants/{id}", etudiant.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nom":"Étudiant modifié","email":"etu-preserve@test.tn","classe":"GL3"}
                                """))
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
                        autre.getId(), stage.getId()))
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

        mockMvc.perform(put("/api/enseignants/{enseignantId}/stages/{stageId}/reunions/{reunionId}",
                        encadrant.getId(), stageEncadre.getId(), reunion.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"date":"2027-03-02","compteRendu":"Modification"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(put("/api/enseignants/{enseignantId}/stages/{stageId}/etapes/{etapeId}/valider",
                        encadrant.getId(), stageEncadre.getId(), etape.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private Enseignant enseignant(String email) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant de test");
        enseignant.setEmail(email);
        return enseignant;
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
