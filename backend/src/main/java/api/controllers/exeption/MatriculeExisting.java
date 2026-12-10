package api.controllers.exeption;

public class MatriculeExisting extends RuntimeException {

    public MatriculeExisting(String message) {
        super(message);
    }
    
}
