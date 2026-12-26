package tn.iit.stages;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import tn.iit.stages.entity.*;
import tn.iit.stages.repository.*;
import tn.iit.stages.service.EtapeService;

@SpringBootTest
@Transactional
class PersistanceTest {

    @Autowired
    private EnseignantRepository enseignants;

    @Autowired
    private EtudiantRepository etudiants;

    @Autowired
    private StageRepository stages;

    @Autowired
    private EntrepriseRepository entreprises;

    @Autowired
    private EtapeService etapeService;

    @Test
    void retrouveLesEtudiantsDunEncadrant() {
        Enseignant enseignant = enseignants.save(enseignant("test1@iit.tn"));
        Etudiant etudiant = etudiant("etu1@iit.tn");
        etudiant.setEncadrant(enseignant);
        etudiants.save(etudiant);

        assertThat(etudiants.findByEncadrantId(enseignant.getId()))
                .extracting(Etudiant::getEmail)
                .containsExactly("etu1@iit.tn");
    }

    @Test
    void refuseUnEmailEnDouble() {
        enseignants.saveAndFlush(enseignant("double@iit.tn"));

        assertThatThrownBy(() -> enseignants.saveAndFlush(enseignant("double@iit.tn")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void uneEtapeEstDeclareePuisValidee() {
        Entreprise entreprise = new Entreprise();
        entreprise.setNom("Entreprise test");
        entreprises.save(entreprise);

        Stage stage = new Stage();
        stage.setSujet("Sujet test");
        stage.setDateDebut(java.time.LocalDate.of(2027, 2, 1));
        stage.setDateFin(java.time.LocalDate.of(2027, 5, 31));
        stage.setEtudiant(etudiants.save(etudiant("etu2@iit.tn")));
        stage.setEntreprise(entreprise);
        stages.save(stage);

        EtapeStage etape = new EtapeStage();
        etape.setTitre("Conception");
        Long id = etapeService.ajouter(stage.getId(), etape).getId();

        assertThatThrownBy(() -> etapeService.valider(id)).isInstanceOf(IllegalStateException.class);

        etapeService.declarer(id, 80, "Diagrammes terminés");
        etapeService.valider(id);

        assertThat(etapeService.trouver(id).getStatut()).isEqualTo(StatutEtape.VALIDEE);
    }

    private Enseignant enseignant(String email) {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Enseignant test");
        enseignant.setEmail(email);
        return enseignant;
    }

    private Etudiant etudiant(String email) {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Etudiant test");
        etudiant.setEmail(email);
        etudiant.setClasse("GL3");
        return etudiant;
    }
}
