package usecase.registration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import data.AgentData;
import data.TrainingData;
import domaine.entity.Agent;
import domaine.entity.RegistrationAgentInTraining;
import domaine.entity.RegistrationStatus;
import domaine.entity.Training;
import usecase.data.AgentDataUsecase;
import usecase.data.TrainingDataUsecase;
import usecase.exceptions.InvalidTrainingNumberExeception;
import usecase.exceptions.InvalideAgentsException;
import usecase.exceptions.RegistrationRefuseException;
import usecase.mock.FakeAgentRepository;
import usecase.mock.FakeRegistrationRepository;
import usecase.mock.FakeTrainingRepository;

public class SetRegistrationTrainingTest {
    private FakeAgentRepository fakeAgentRepo;
    private FakeRegistrationRepository fakeRegistrationRepo;
    private FakeTrainingRepository fakeTrainingRepo;
    private SetRegistrationAgentTraining setRegistrationAgentTraining;

    @BeforeEach
    void setUp() {
        fakeTrainingRepo = new FakeTrainingRepository();
        fakeAgentRepo = new FakeAgentRepository();
        fakeRegistrationRepo = new FakeRegistrationRepository();
        setRegistrationAgentTraining = new SetRegistrationAgentTraining(fakeAgentRepo, fakeTrainingRepo,
                fakeRegistrationRepo);
    }

    // ---------- Helpers ----------

    /** Insère l'agent et renvoie son matricule. */
    private int insertAgent(Agent agent) {
        AgentDataUsecase.insertAgentInRepo(agent, fakeAgentRepo);
        return agent.getMatricule();
    }

    /** Insère la formation et renvoie son numéro. */
    private int insertTraining(Training training) {
        TrainingDataUsecase.insertTrainingInRepo(training, fakeTrainingRepo);
        return training.getTrainingNumber();
    }

    /** Enregistre directement une inscription de l'agent à une formation. */
    private void insertRegistration(int matricule, int trainingNumber, RegistrationStatus status) {
        fakeRegistrationRepo.save(new RegistrationAgentInTraining(
                LocalDate.now(), LocalDate.now().plusDays(5), status, matricule, trainingNumber));
    }

    // ---------- Données manquantes ----------

    @Test
    @DisplayName("Doit lever une exception si l'agent n'existe pas")
    void agent_inexistant() {
        int matricule = AgentData.agentWithSkillForCE().getMatricule();
        int formationNumber = insertTraining(TrainingData.trainingCE());

        InvalideAgentsException e = assertThrows(InvalideAgentsException.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette agent n'existe pas: " + matricule, e.getMessage());
    }

    @Test
    @DisplayName("Doit lever une exception si la formation n'existe pas")
    void formation_inexistante() {
        int matricule = insertAgent(AgentData.agentWithSkillForCE());
        int formationNumber = TrainingData.trainingCE().getTrainingNumber();

        InvalidTrainingNumberExeception e = assertThrows(InvalidTrainingNumberExeception.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette formation n'existe pas: " + formationNumber, e.getMessage());
        assertTrue(fakeRegistrationRepo.findByAgent(matricule).isEmpty());
    }

    // ---------- Refus ----------

    @Test
    @DisplayName("Un agent ne peut pas s'inscrire à une formation sans les compétences requises")
    void agent_sans_competences_requises_est_refuse() {
        int matricule = insertAgent(AgentData.agentWithoutSkillForCE());
        int formationNumber = insertTraining(TrainingData.trainingCE());

        RegistrationRefuseException e = assertThrows(RegistrationRefuseException.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette agent n'a pas les compétences requise", e.getMessage());
        assertTrue(fakeRegistrationRepo.findByAgent(matricule).isEmpty());
    }

    @Test
    @DisplayName("Un agent qui a déjà la compétence ne peut pas s'inscrire à la formation")
    void agent_avec_deja_la_competence_ne_peut_pas_inscrire() {
        int matricule = insertAgent(AgentData.agentCE());
        int formationNumber = insertTraining(TrainingData.trainingCE());

        RegistrationRefuseException e = assertThrows(RegistrationRefuseException.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette agent n'a pas les compétences requise", e.getMessage());
        assertTrue(fakeRegistrationRepo.findByAgent(matricule).isEmpty());
    }

    @Test
    @DisplayName("Un agent ne peut pas s'inscrire à une formation qui a commencé")
    void date_training_passe() {
        int matricule = insertAgent(AgentData.agentWithSkillForCE());
        int formationNumber = insertTraining(TrainingData.trainingWithStartDateInPast());

        RegistrationRefuseException e = assertThrows(RegistrationRefuseException.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette formation à déja commencé", e.getMessage());
        assertTrue(fakeRegistrationRepo.findByAgent(matricule).isEmpty());
    }

    @Test
    @DisplayName("Un agent déjà inscrit ne peut pas se réinscrire à la même formation")
    void agent_deja_inscrit() {
        int matricule = insertAgent(AgentData.agentWithSkillForCE());
        int formationNumber = insertTraining(TrainingData.trainingCE());
        insertRegistration(matricule, formationNumber, RegistrationStatus.PENDING);

        RegistrationRefuseException e = assertThrows(RegistrationRefuseException.class,
                () -> setRegistrationAgentTraining.execute(matricule, formationNumber));

        assertEquals("Cette agent est déjà inscrit à cette formation agent id: " + matricule
                + " training id: " + formationNumber, e.getMessage());
        assertEquals(1, fakeRegistrationRepo.findByAgent(matricule).size());
    }

    // ---------- Cas nominaux ----------

    @Test
    @DisplayName("Un agent peut s'inscrire s'il a toutes les compétences")
    void agent_inscrit() {
        int matricule = insertAgent(AgentData.agentWithSkillForCE());
        int formationNumber = insertTraining(TrainingData.trainingCE());

        setRegistrationAgentTraining.execute(matricule, formationNumber);

        List<RegistrationAgentInTraining> registrations = fakeRegistrationRepo.findByAgent(matricule);
        assertEquals(1, registrations.size());
        RegistrationAgentInTraining registration = registrations.get(0);
        assertEquals(formationNumber, registration.getIdTraining());
        assertEquals(RegistrationStatus.PENDING, registration.getStatut());
    }

    @Test
    @DisplayName("Un agent inscrit à une autre formation peut s'inscrire à celle-ci")
    void agent_inscrit_a_une_autre_formation() {
        int matricule = insertAgent(AgentData.agentWithSkillForCE());
        int formationNumber = insertTraining(TrainingData.trainingCE());
        int autreFormation = formationNumber + 100;
        insertRegistration(matricule, autreFormation, RegistrationStatus.DONE);

        setRegistrationAgentTraining.execute(matricule, formationNumber);

        List<RegistrationAgentInTraining> registrations = fakeRegistrationRepo.findByAgent(matricule);
        assertEquals(1, registrations.size());
        assertTrue(registrations.stream().anyMatch(r -> r.getIdTraining() == formationNumber));
    }
}