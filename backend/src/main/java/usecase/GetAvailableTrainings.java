package usecase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import domaine.entity.Agent;
import domaine.entity.RegistrationAgentInTraining;
import domaine.repository.AgentRepository;
import domaine.repository.RegistrationAgentInTrainingRepository;
import domaine.repository.TrainingRepository;
import usecase.DTO.TrainingOption;
import usecase.exceptions.InvalideAgentsException;

public class GetAvailableTrainings {
    private AgentRepository agentRepo;
    private TrainingRepository trainingRepo;
    private RegistrationAgentInTrainingRepository registrationAgentInTrainingRepo;

    

    public GetAvailableTrainings(AgentRepository agentRepo, TrainingRepository trainingRepo,
            RegistrationAgentInTrainingRepository registrationAgentInTrainingRepo) {
        this.agentRepo = agentRepo;
        this.trainingRepo = trainingRepo;
        this.registrationAgentInTrainingRepo = registrationAgentInTrainingRepo;
    }



    public List<TrainingOption> execute(int matricule) {

        Agent agent = agentRepo.findByMatricule(matricule);

        if (agent == null) {
            throw new InvalideAgentsException("Agent introuvable");
        }

        List<RegistrationAgentInTraining> registrations = registrationAgentInTrainingRepo.findByAgent(matricule);
        List<Integer> trainingIdInRegistrations = new ArrayList<Integer>(); 

        if (!registrations.isEmpty()){
            for(RegistrationAgentInTraining regi : registrations){
                trainingIdInRegistrations.add(regi.getIdTraining());
            }
        }

        LocalDate today = LocalDate.now();
        List<TrainingOption> trainings = trainingRepo.findAll().stream()
                .filter(training -> !training.getStartDate().isBefore(today))
                .filter(agent::canRegistrationTraining)
                .sorted((a, b) -> a.getStartDate().compareTo(b.getStartDate()))
                .filter(training -> !trainingIdInRegistrations.contains(training.getTrainingNumber()))
                .map(TrainingOption::from)
                .toList();
        return trainings;

    }
}
