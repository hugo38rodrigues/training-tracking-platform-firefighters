package usecase;

import java.util.ArrayList;
import java.util.List;

import domaine.entity.Skill;
import domaine.entity.Training;
import domaine.repository.SkillRepository;
import domaine.repository.TrainingRepository;
import usecase.exceptions.InvalidTrainingNumberExeception;

public class AddTraining {
    private TrainingRepository trainingRepo;
    private SkillRepository skillRepo;

    public AddTraining(TrainingRepository trainingRepo, SkillRepository skillRepo) {
        this.trainingRepo = trainingRepo;
        this.skillRepo = skillRepo;
    }

    public void execute(Training training) {

        if (trainingRepo.existsByTrainingNumber(training.getTrainingNumber())) {
            throw new InvalidTrainingNumberExeception("Cette formation existe déjà: " + training.getTrainingNumber());
        }

        List<Skill> skillNeededComplete = new ArrayList<>();
        List<Skill> skillDelivredComplete = new ArrayList<>();

        for (Skill skill : training.getSkillsNeeded()) {
            Skill found = skillRepo.findByName(skill.getName());
            if (found == null) {
                throw new IllegalArgumentException("Compétence inconnue : " + skill.getName());
            }
            skillNeededComplete.add(found);
        }

        for (Skill skill : training.getSkillDelivered()) {
            Skill found = skillRepo.findByName(skill.getName());
            if (found == null) {
                throw new IllegalArgumentException("Compétence inconnue : " + skill.getName());
            }
            skillDelivredComplete.add(found);
        }

        training.setSkillDelivered(skillDelivredComplete);
        training.setSkillsNeeded(skillNeededComplete);
        trainingRepo.addTraining(training);
    }

}
