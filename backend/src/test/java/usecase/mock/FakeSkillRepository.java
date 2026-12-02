package usecase.mock;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import domaine.entity.Skill;
import domaine.repository.SkillRepository;

public class FakeSkillRepository implements SkillRepository {

    private final Map<String, Skill> storage = new HashMap<>();


    public FakeSkillRepository(List<Skill> skills) {
        for (Skill skill : skills) {
            storage.put(skill.getName(), skill);
        }
    }

    @Override
    public Skill findByName(String name) {
        return storage.get(name);
    }
}