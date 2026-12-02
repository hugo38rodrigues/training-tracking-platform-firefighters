package data;

import java.util.ArrayList;
import java.util.List;

import domaine.entity.Skill;

public class SkillData {

    public static List<Skill> skillsforCE() {

        List<Skill> skills= new ArrayList<>(List.of(
                    new Skill("EQ DIV HYM"), new Skill("EQ EA"), new Skill("EQ INC"),
                    new Skill("EQ PMA"), new Skill("EQ PPBE"), new Skill("EQ SSUAP")));
        int i = 0;
        for (Skill skill : skills) {
            skill.setId(i);
            i++;
        }
        return skills;
    
    }

    public static List<Skill> skillsCE() {
        List<Skill> skills = skillsforCE();
        Skill skill = new Skill("CE INC");
        skill.setId(10);
        skills.add(skill);
        return skills;
    }

    public static List<Skill> skillsNotForCE() {
        List<Skill> skills =  new ArrayList<>(List.of(
                new Skill("EQ DIV HYM"), new Skill("EQ EA"), new Skill("EQ INC"),
                new Skill("EQ PMA"), new Skill("EQ PPBE")));
        int i = 0;
        for (Skill skill : skills) {
            skill.setId(i);
            i++;
        }
        return skills;

    }
}