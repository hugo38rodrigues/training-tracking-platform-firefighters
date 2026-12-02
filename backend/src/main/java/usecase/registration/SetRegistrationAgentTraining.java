package usecase.registration;

import java.time.LocalDate;

import domaine.entity.Agent;
import domaine.entity.RegistrationAgentInTraining;
import domaine.entity.RegistrationStatus;
import domaine.entity.Training;
import domaine.repository.AgentRepository;
import domaine.repository.RegistrationAgentInTrainingRepository;
import domaine.repository.TrainingRepository;
import usecase.exceptions.InvalidTrainingNumberExeception;
import usecase.exceptions.InvalideAgentsException;
import usecase.exceptions.RegistrationRefuseException;

public class SetRegistrationAgentTraining {
    private AgentRepository agentRepo;
    private TrainingRepository trainingRepo;
    private RegistrationAgentInTrainingRepository registrationRepo;

    public SetRegistrationAgentTraining(AgentRepository agentRepo, TrainingRepository trainingRepo,
            RegistrationAgentInTrainingRepository registrationRepo) {
        this.agentRepo = agentRepo;
        this.trainingRepo = trainingRepo;
        this.registrationRepo = registrationRepo;
    }

    public void execute(int matricule, int trainingNumber) {
        Agent agent = agentRepo.findByMatricule(matricule);
        Training training = trainingRepo.findByTrainingNumber(trainingNumber);
        LocalDate today = LocalDate.now();

        if (agent == null) {
            throw new InvalideAgentsException("Cette agent n'existe pas: " + matricule);
        }

        if (training == null) {
            throw new InvalidTrainingNumberExeception("Cette formation n'existe pas: " + trainingNumber);
        }

        if (!agent.canRegistrationTraining(training)) {
            throw new RegistrationRefuseException("Cette agent n'a pas les compétences requise");
        }

        if (training.getStartDate().isBefore(today)) {
            throw new RegistrationRefuseException("Cette formation à déja commencé");
        }

        boolean alreadyRegistered = registrationRepo.findByAgent(matricule).stream()
                .anyMatch(registration -> registration.getIdTraining() == trainingNumber);

        if (alreadyRegistered) {
            throw new RegistrationRefuseException("Cette agent est déjà inscrit à cette formation agent id: "
                    + matricule + " training id: " + trainingNumber);
        }

        RegistrationAgentInTraining registration = new RegistrationAgentInTraining(today, training.getEndDate(),
                RegistrationStatus.PENDING, matricule, trainingNumber);

        registrationRepo.save(registration);
    }
}