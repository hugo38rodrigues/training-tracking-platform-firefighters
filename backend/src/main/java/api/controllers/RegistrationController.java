package api.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import api.controllers.DTO.RegistationDTO;
import usecase.registration.DoneTraining;
import usecase.registration.SetRegistrationAgentTraining;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final SetRegistrationAgentTraining setRegistration;
    private final DoneTraining doneTraining;

    public RegistrationController(SetRegistrationAgentTraining setRegistration, DoneTraining doneTraining) {
        this.setRegistration = setRegistration;
        this.doneTraining = doneTraining;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registrationAgent(@RequestBody RegistationDTO.setRegistrationDTO params) {
        setRegistration.execute(params.matricule(), params.trainingNumber());
    }
    
    @PostMapping("/status")
    @ResponseStatus(HttpStatus.OK)
    public void registrationAgent(@RequestBody RegistationDTO.setChangeStatus  params) {
        System.out.println(params);
        doneTraining.execute(params.matricule(), params.registrationId());
    }
    

    
}
