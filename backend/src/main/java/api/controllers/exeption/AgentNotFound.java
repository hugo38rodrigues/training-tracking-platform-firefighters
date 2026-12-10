package api.controllers.exeption;

public class AgentNotFound extends RuntimeException {

    public AgentNotFound(String message) {
        super(message);
    }
    
}
