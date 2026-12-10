package usecase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import api.controllers.exeption.AgentNotHasSkill;
import api.controllers.exeption.MatriculeExisting;
import domaine.entity.Agent;
import domaine.entity.RankCalculator;
import domaine.entity.RankCondition;
import domaine.entity.Skill;
import domaine.repository.AgentRepository;
import domaine.repository.RankConditionRepository;
import domaine.repository.SkillRepository;
import usecase.exceptions.InvalidMatriculesException;

public class AddAgent {
    private AgentRepository agentRepo;
    private SkillRepository skillRepo;
    private RankConditionRepository rankConditionRepo;

    public AddAgent(AgentRepository agentRepo, SkillRepository skillRepo, RankConditionRepository rankConditionRepo) {
        this.agentRepo = agentRepo;
        this.skillRepo = skillRepo;
        this.rankConditionRepo = rankConditionRepo;
    }


    public void execute(Agent agent) {
        RankCalculator rankCalculator = new RankCalculator();

        if (agentRepo.existsByMatricule(agent.getMatricule())) {
            throw new MatriculeExisting("Ce matricule existe déjà: " + agent.getMatricule());
        }
        
        if (String.valueOf(agent.getMatricule()).length() != 5) {
            throw new InvalidMatriculesException("Ce matricule est beaucoup trop long");
        }
        
        List<RankCondition> rules= rankConditionRepo.getRankCondition().stream().filter((RankCondition ruleWithRankAgent) -> ruleWithRankAgent.getRank() ==agent.getRank()).toList();
        System.out.println(rules);
        if(!rankCalculator.validation(agent,rules.getFirst(), LocalDate.now())){
            throw new AgentNotHasSkill("Cet agent n'a pas les bonnes compétences ou ancienneté pour son grade: "+ agent.getRank());
        }



        List<Skill> skillsDb = new ArrayList<>();
        for (Skill skill : agent.getSkills()) {
            skillsDb.add(skillRepo.findByName(skill.getName()));
        }
        agent.setSkills(skillsDb);
        agentRepo.add(agent);

    }

}
