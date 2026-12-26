package tn.iit.stages.config;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.iit.stages.entity.Enseignant;
import tn.iit.stages.entity.Entreprise;
import tn.iit.stages.entity.EtapeStage;
import tn.iit.stages.entity.Etudiant;
import tn.iit.stages.entity.Livrable;
import tn.iit.stages.entity.Observation;
import tn.iit.stages.entity.Reunion;
import tn.iit.stages.entity.Stage;
import tn.iit.stages.entity.StatutEtape;
import tn.iit.stages.entity.StatutStage;
import tn.iit.stages.repository.EnseignantRepository;
import tn.iit.stages.repository.EntrepriseRepository;
import tn.iit.stages.repository.EtapeStageRepository;
import tn.iit.stages.repository.EtudiantRepository;
import tn.iit.stages.repository.LivrableRepository;
import tn.iit.stages.repository.ObservationRepository;
import tn.iit.stages.repository.ReunionRepository;
import tn.iit.stages.repository.StageRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeStageRepository etapeStageRepository;
    private final ReunionRepository reunionRepository;
    private final ObservationRepository observationRepository;
    private final LivrableRepository livrableRepository;

    public DataInitializer(
            EnseignantRepository enseignantRepository,
            EtudiantRepository etudiantRepository,
            EntrepriseRepository entrepriseRepository,
            StageRepository stageRepository,
            EtapeStageRepository etapeStageRepository,
            ReunionRepository reunionRepository,
            ObservationRepository observationRepository,
            LivrableRepository livrableRepository) {
        this.enseignantRepository = enseignantRepository;
        this.etudiantRepository = etudiantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeStageRepository = etapeStageRepository;
        this.reunionRepository = reunionRepository;
        this.observationRepository = observationRepository;
        this.livrableRepository = livrableRepository;
    }

    @Override
    public void run(String... args) {
        if (enseignantRepository.count() > 0) {
            return;
        }

        Enseignant ens1 = new Enseignant();
        ens1.setNom("Dr. Karim Mansouri");
        ens1.setEmail("karim.mansouri@iit.tn");
        ens1 = enseignantRepository.save(ens1);

        Enseignant ens2 = new Enseignant();
        ens2.setNom("Pr. Sonia Haddad");
        ens2.setEmail("sonia.haddad@iit.tn");
        ens2 = enseignantRepository.save(ens2);

        Etudiant etu1 = new Etudiant();
        etu1.setNom("Amine Ben Ali");
        etu1.setEmail("amine.benali@iit.tn");
        etu1.setClasse("GLID 3");
        etu1.setEncadrant(ens1);
        etu1 = etudiantRepository.save(etu1);

        Etudiant etu2 = new Etudiant();
        etu2.setNom("Salma Trabelsi");
        etu2.setEmail("salma.trabelsi@iit.tn");
        etu2.setClasse("GLID 3");
        etu2.setEncadrant(ens1);
        etu2 = etudiantRepository.save(etu2);

        Etudiant etu3 = new Etudiant();
        etu3.setNom("Youssef Gharbi");
        etu3.setEmail("youssef.gharbi@iit.tn");
        etu3.setClasse("GLID 3");
        etu3.setEncadrant(ens2);
        etu3 = etudiantRepository.save(etu3);

        Entreprise ent1 = new Entreprise();
        ent1.setNom("TechSfax Solutions");
        ent1.setAdresse("Route de Tunis, Km 4, Sfax");
        ent1.setContact("contact@techsfax.tn");
        ent1 = entrepriseRepository.save(ent1);

        Entreprise ent2 = new Entreprise();
        ent2.setNom("NovaDev Tunisia");
        ent2.setAdresse("Centre Urbain Nord, Tunis");
        ent2.setContact("rh@novadev.tn");
        ent2 = entrepriseRepository.save(ent2);

        Stage stage1 = new Stage();
        stage1.setSujet("Plateforme de gestion intelligente des stages");
        stage1.setDateDebut(LocalDate.of(2027, 2, 1));
        stage1.setDateFin(LocalDate.of(2027, 5, 31));
        stage1.setStatut(StatutStage.EN_COURS);
        stage1.setEtudiant(etu1);
        stage1.setEntreprise(ent1);
        stage1 = stageRepository.save(stage1);

        Stage stage2 = new Stage();
        stage2.setSujet("Application mobile de suivi logistique");
        stage2.setDateDebut(LocalDate.of(2027, 2, 15));
        stage2.setDateFin(LocalDate.of(2027, 6, 15));
        stage2.setStatut(StatutStage.EN_COURS);
        stage2.setEtudiant(etu2);
        stage2.setEntreprise(ent2);
        stage2 = stageRepository.save(stage2);

        Stage stage3 = new Stage();
        stage3.setSujet("Tableau de bord decisionnel ventes");
        stage3.setDateDebut(LocalDate.of(2026, 6, 1));
        stage3.setDateFin(LocalDate.of(2026, 8, 31));
        stage3.setStatut(StatutStage.TERMINE);
        stage3.setEtudiant(etu3);
        stage3.setEntreprise(ent1);
        stage3 = stageRepository.save(stage3);

        EtapeStage etape1 = new EtapeStage();
        etape1.setTitre("Analyse des besoins");
        etape1.setAvancement(100);
        etape1.setStatut(StatutEtape.VALIDEE);
        etape1.setStage(stage1);
        etapeStageRepository.save(etape1);

        EtapeStage etape2 = new EtapeStage();
        etape2.setTitre("Conception UML et modele JPA");
        etape2.setAvancement(60);
        etape2.setStatut(StatutEtape.DECLAREE);
        etape2.setStage(stage1);
        etapeStageRepository.save(etape2);

        EtapeStage etape3 = new EtapeStage();
        etape3.setTitre("Developpement de l'API REST");
        etape3.setAvancement(0);
        etape3.setStatut(StatutEtape.A_FAIRE);
        etape3.setStage(stage1);
        etapeStageRepository.save(etape3);

        EtapeStage etape4 = new EtapeStage();
        etape4.setTitre("Etude de l'existant");
        etape4.setAvancement(100);
        etape4.setStatut(StatutEtape.VALIDEE);
        etape4.setStage(stage2);
        etapeStageRepository.save(etape4);

        EtapeStage etape5 = new EtapeStage();
        etape5.setTitre("Prototype interface mobile");
        etape5.setAvancement(40);
        etape5.setStatut(StatutEtape.DECLAREE);
        etape5.setStage(stage2);
        etapeStageRepository.save(etape5);

        EtapeStage etape6 = new EtapeStage();
        etape6.setTitre("Rapport final et soutenance");
        etape6.setAvancement(100);
        etape6.setStatut(StatutEtape.VALIDEE);
        etape6.setStage(stage3);
        etapeStageRepository.save(etape6);

        Reunion r1 = new Reunion();
        r1.setDate(LocalDate.of(2027, 2, 10));
        r1.setCompteRendu("Validation du cahier des charges et du planning.");
        r1.setStage(stage1);
        reunionRepository.save(r1);

        Reunion r2 = new Reunion();
        r2.setDate(LocalDate.of(2027, 2, 22));
        r2.setCompteRendu("Revue des maquettes et des premiers écrans.");
        r2.setStage(stage2);
        reunionRepository.save(r2);

        Observation o1 = new Observation();
        o1.setTexte("Bon démarrage sur la modélisation des données.");
        o1.setRecommandation("Ajouter des contraintes de validation sur les formulaires.");
        o1.setDate(LocalDate.of(2027, 2, 12));
        o1.setStage(stage1);
        observationRepository.save(o1);

        Observation o2 = new Observation();
        o2.setTexte("Architecture claire et bien découpée.");
        o2.setRecommandation("Prévoir des tests sur les cas d'erreur.");
        o2.setDate(LocalDate.of(2027, 2, 24));
        o2.setStage(stage2);
        observationRepository.save(o2);

        Livrable l1 = new Livrable();
        l1.setTitre("Cahier des charges v1");
        l1.setUrl("https://example.com/stages/cahier-des-charges.pdf");
        l1.setDateDepot(LocalDate.of(2027, 2, 9));
        l1.setStage(stage1);
        livrableRepository.save(l1);

        Livrable l2 = new Livrable();
        l2.setTitre("Depot prototype mobile");
        l2.setUrl("https://github.com/example/suivi-logistique-demo");
        l2.setDateDepot(LocalDate.of(2027, 2, 25));
        l2.setStage(stage2);
        livrableRepository.save(l2);
    }
}
