package usecase.registration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import data.AgentData;
import data.RegistrationTrainingData;
import data.TrainingData;
import domaine.entity.Agent;
import domaine.entity.Rank;
import domaine.entity.RankCalculator;
import domaine.entity.RegistrationStatus;
import usecase.data.AgentDataUsecase;
import usecase.data.RegistrationTrainingUsecase;
import usecase.data.TrainingDataUsecase;
import usecase.exceptions.InvalidRegistrationException;
import usecase.exceptions.InvalidStatusException;
import usecase.exceptions.InvalidTrainingNumberExeception;
import usecase.exceptions.InvalideAgentsException;
import usecase.mock.FakeAgentRepository;
import usecase.mock.FakeRankConditionRepository;
import usecase.mock.FakeRegistrationRepository;
import usecase.mock.FakeTrainingRepository;

public class DoneTrainingTest {
    private FakeAgentRepository fakeAgentRepository;
    private FakeRegistrationRepository fakeRegistrationRepository;
    private FakeRankConditionRepository fakeRankConditionRepository;
    private FakeTrainingRepository fakeTrainingRepository;
    private RankCalculator rankCalculator;
    private DoneTraining doneTraining;

    @BeforeEach
    void setUp() {
        fakeAgentRepository = new FakeAgentRepository();
        fakeTrainingRepository = new FakeTrainingRepository();
        fakeRegistrationRepository = new FakeRegistrationRepository();
        fakeRankConditionRepository = new FakeRankConditionRepository();
        rankCalculator = new RankCalculator();
        doneTraining = new DoneTraining(fakeRegistrationRepository, fakeAgentRepository, fakeTrainingRepository,
                fakeRankConditionRepository, rankCalculator);
    }

    // ---------- Helpers ----------

    /** Insère une inscription liée à la formation n°1 et renvoie son id. */
    private int insertRegistration(RegistrationStatus status) {
        return RegistrationTrainingUsecase.insertRegistrationInRepo(
                RegistrationTrainingData.registration(status), 1, fakeRegistrationRepository);
    }

    /** Insère la formation CE (n°1), celle référencée par l'inscription. */
    private void insertTraining() {
        TrainingDataUsecase.insertTrainingInRepo(TrainingData.trainingCE(), fakeTrainingRepository);
    }

    /** Insère l'agent et renvoie son matricule. */
    private int insertAgent(Agent agent) {
        AgentDataUsecase.insertAgentInRepo(agent, fakeAgentRepository);
        return agent.getMatricule();
    }

    // ---------- Données manquantes ----------

    @Test
    @DisplayName("Doit lever une exception si l'inscription n'existe pas")
    void registration_not_exist() {
        InvalidRegistrationException e = assertThrows(InvalidRegistrationException.class,
                () -> doneTraining.execute(1, 1));

        assertEquals("La formation n'existe pas: 1", e.getMessage());
    }

    @Test
    @DisplayName("Doit lever une exception si la formation de l'inscription n'existe pas")
    void training_not_exist() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        InvalidTrainingNumberExeception e = assertThrows(InvalidTrainingNumberExeception.class,
                () -> doneTraining.execute(matricule, registrationId));

        assertEquals("La formation n'existe pas" + registrationId, e.getMessage());
    }

    @Test
    @DisplayName("Doit lever une exception si l'agent n'existe pas")
    void agent_not_exist() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = AgentData.agentWithSkillForCE().getMatricule();

        InvalideAgentsException e = assertThrows(InvalideAgentsException.class,
                () -> doneTraining.execute(matricule, registrationId));

        assertEquals("Cette agent n'existe pas" + matricule, e.getMessage());
    }

    // ---------- Statut de l'inscription ----------

    @ParameterizedTest(name = "Une inscription {0} ne peut pas être validée")
    @EnumSource(value = RegistrationStatus.class, names = { "FAILED", "CANCEL" })
    void training_status_failed_or_cancel(RegistrationStatus status) {
        int registrationId = insertRegistration(status);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        InvalidStatusException e = assertThrows(InvalidStatusException.class,
                () -> doneTraining.execute(matricule, registrationId));

        assertEquals("Une formation ne peut pas être fini si elle est annulé ou échoué", e.getMessage());
        assertEquals(status, fakeRegistrationRepository.findById(registrationId).getStatut());
    }

    @ParameterizedTest(name = "Une inscription {0} ne peut pas être validée")
    @EnumSource(value = RegistrationStatus.class, names = { "PENDING", "DONE" })
    void training_status_pending_or_done(RegistrationStatus status) {
        int registrationId = insertRegistration(status);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        InvalidStatusException e = assertThrows(InvalidStatusException.class,
                () -> doneTraining.execute(matricule, registrationId));

        assertEquals("Une formation ne peut pas être fini si elle n'a pas commencé ou déjà fini", e.getMessage());
        assertEquals(status, fakeRegistrationRepository.findById(registrationId).getStatut());
    }

    // ---------- Cas nominal : montée en grade ----------

    @Test
    @DisplayName("Doit passer l'inscription à DONE quand la formation est validée")
    void training_status_done() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        doneTraining.execute(matricule, registrationId);

        assertEquals(RegistrationStatus.DONE, fakeRegistrationRepository.findById(registrationId).getStatut());
    }

    @Test
    @DisplayName("Doit faire monter l'agent en grade si les compétences sont complètes")
    void rank_agent_lvl_up() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        doneTraining.execute(matricule, registrationId);

        Agent agent = fakeAgentRepository.findByMatricule(matricule);
        assertEquals(Rank.CAPORAL, agent.getRank());
        assertEquals(LocalDate.now(), agent.getRankStartDate());
    }

    @Test
    @DisplayName("Doit donner à l'agent les compétences délivrées par la formation")
    void agent_receives_delivered_skills() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithSkillForCE());

        doneTraining.execute(matricule, registrationId);

        assertEquals(AgentData.agentCE().getSkills(),
                fakeAgentRepository.findByMatricule(matricule).getSkills());
    }

    // ---------- Prérequis non remplis ----------

    @Test
    @DisplayName("Doit lever une exception si l'agent ne remplit pas les prérequis du grade suivant")
    void rank_agent_not_lvl_up() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithoutSkillForCE());

        InvalideAgentsException e = assertThrows(InvalideAgentsException.class,
                () -> doneTraining.execute(matricule, registrationId));

        assertEquals("Cette agent ne valide pas les prérequis pour passer au grade suivant", e.getMessage());
    }

    @Test
    @DisplayName("Ne doit rien modifier si l'agent ne remplit pas les prérequis")
    void rank_agent_not_lvl_up_nothing_changes() {
        int registrationId = insertRegistration(RegistrationStatus.IN_PROGRESS);
        insertTraining();
        int matricule = insertAgent(AgentData.agentWithoutSkillForCE());

        assertThrows(InvalideAgentsException.class, () -> doneTraining.execute(matricule, registrationId));

        Agent agent = fakeAgentRepository.findByMatricule(matricule);
        assertEquals(Rank.SAPEUR_PREMIERE_CLASSE, agent.getRank());
        assertEquals(LocalDate.parse("2022-03-26"), agent.getRankStartDate());
        assertEquals(RegistrationStatus.IN_PROGRESS,
                fakeRegistrationRepository.findById(registrationId).getStatut());
    }
}