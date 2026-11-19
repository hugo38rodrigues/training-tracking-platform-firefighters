package api.controllers.DTO;


public class RegistationDTO{

    public record setRegistrationDTO(int matricule, int trainingNumber){

    }

    public record setChangeStatus(int matricule, int registrationId){
    }

} 
