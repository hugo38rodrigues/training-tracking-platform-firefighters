package usecase.registration;

import java.time.LocalDate;
import java.util.List;

import domaine.entity.Agent;
import domaine.entity.Rank;
import domaine.entity.RankCalculator;
import domaine.entity.RankCondition;
import domaine.entity.RegistrationAgentInTraining;
import domaine.entity.RegistrationStatus;
import domaine.entity.Training;
import domaine.repository.AgentRepository;
import domaine.repository.RankConditionRepository;
import domaine.repository.RegistrationAgentInTrainingRepository;
import domaine.repository.TrainingRepository;
import usecase.exceptions.InvalidRegistrationException;
import usecase.exceptions.InvalidStatusException;
import usecase.exceptions.InvalidTrainingNumberExeception;
import usecase.exceptions.InvalideAgentsException;

public class DoneTraining {
    private RegistrationAgentInTrainingRepository registrationRepo;
    private AgentRepository agentRepo;
    private RankConditionRepository rankConditionRepo;
    private TrainingRepository trainingRepo;
    private RankCalculator rankCalculator;

    public DoneTraining(RegistrationAgentInTrainingRepository registrationRepo, AgentRepository agentRepo,
            TrainingRepository trainingRepo,
            RankConditionRepository rankConditionRepo, RankCalculator rankCalculator) {
        this.registrationRepo = registrationRepo;
        this.agentRepo = agentRepo;
        this.rankConditionRepo = rankConditionRepo;
        this.rankCalculator = rankCalculator;
        this.trainingRepo = trainingRepo;
    }

    public void execute(int matricule, int registrationId) {
        LocalDate today = LocalDate.now();
        RegistrationAgentInTraining registration = registrationRepo.findById(registrationId);

        if (registration == null) {
            throw new InvalidRegistrationException("La formation n'existe pas: " + registrationId);
        }

        Training training = trainingRepo.findByTrainingNumber(registration.getIdTraining());
        Agent agent = agentRepo.findByMatricule(matricule);

        if (training == null) {
            throw new InvalidTrainingNumberExeception("La formation n'existe pas" + registration.getId());
        }

        if (agent == null) {
            throw new InvalideAgentsException("Cette agent n'existe pas" + matricule);
        }

        boolean registrationIsNotFinish = registration.getStatut().equals(RegistrationStatus.CANCEL)
                || registration.getStatut().equals(RegistrationStatus.FAILED);
        boolean registrationIsPendingOrDone = registration.getStatut().equals(RegistrationStatus.PENDING)
                || registration.getStatut().equals(RegistrationStatus.DONE);

        if (registrationIsNotFinish) {
            throw new InvalidStatusException("Une formation ne peut pas être fini si elle est annulé ou échoué");
        }

        if (registrationIsPendingOrDone) {
            throw new InvalidStatusException(
                    "Une formation ne peut pas être fini si elle n'a pas commencé ou déjà fini");
        }

        List<RankCondition> rankCondtions = rankConditionRepo.getRankCondition();

        Rank newRank = rankCalculator.compileNewRank(agent, rankCondtions, today);

        if (newRank == agent.getRank()) {
           throw new InvalideAgentsException("Cette agent ne valide pas les prérequis pour passer au grade suivant");
        }
        
        agent.setRank(newRank);
        agent.setRankStartDate(today);
        agent.setSkills(training.getSkillDelivered());
        registration.setStatut(RegistrationStatus.DONE);
        registrationRepo.update(registration);
        agentRepo.update(agent);
    }

}
