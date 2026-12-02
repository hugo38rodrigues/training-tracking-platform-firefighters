package usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import data.SkillData;
import data.TrainingData;
import usecase.data.TrainingDataUsecase;
import usecase.exceptions.InvalidTrainingNumberExeception;
import usecase.mock.FakeSkillRepository;
import usecase.mock.FakeTrainingRepository;

public class AddTrainingTest {
    private FakeTrainingRepository fakeTrainingRepo;
    private AddTraining addTraining;

    @BeforeEach
    void setUp() {
        fakeTrainingRepo = new FakeTrainingRepository();
        FakeSkillRepository fakeSkillRepo = new FakeSkillRepository(SkillData.skillsCE());
        addTraining = new AddTraining(fakeTrainingRepo, fakeSkillRepo);
    }

    @Test
    @DisplayName("Lève une erreur si la formation existe déjà")
    void formation_existante() {
        TrainingDataUsecase.insertTrainingInRepo(TrainingData.trainingCE(), fakeTrainingRepo);
        InvalidTrainingNumberExeception e = assertThrows(InvalidTrainingNumberExeception.class,
                () -> addTraining.execute(TrainingData.trainingCE()));
        assertEquals("Cette formation existe déjà: " + TrainingData.trainingCE().getTrainingNumber(), e.getMessage());

    }

    @Test
    @DisplayName("Insert une formation dans la base de donnée")
    void formation_non_existante() {

        addTraining.execute(TrainingData.trainingCE());
        System.out.println(TrainingData.trainingCE().getTrainingNumber());
        assertEquals(fakeTrainingRepo.findByTrainingNumber(TrainingData.trainingCE().getTrainingNumber()), TrainingData.trainingCE());
    }
}