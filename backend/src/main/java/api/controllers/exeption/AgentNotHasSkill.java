package api.controllers.exeption;

public class AgentNotHasSkill extends RuntimeException {

    public AgentNotHasSkill(String message) {
        super(message);
    }
    
}
