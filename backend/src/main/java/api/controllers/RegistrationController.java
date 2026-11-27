package api.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import api.controllers.DTO.RegistationDTO;
import usecase.registration.CancelTraining;
import usecase.registration.DoneTraining;
import usecase.registration.FailedTraining;
import usecase.registration.SetRegistrationAgentTraining;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController 
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final CancelTraining cancelTraining;
    private final SetRegistrationAgentTraining setRegistration;
    private final DoneTraining doneTraining;
    private final FailedTraining failedTraining;



    public RegistrationController(CancelTraining cancelTraining, SetRegistrationAgentTraining setRegistration,
            DoneTraining doneTraining, FailedTraining failedTraining) {
        this.cancelTraining = cancelTraining;
        this.setRegistration = setRegistration;
        this.doneTraining = doneTraining;
        this.failedTraining = failedTraining;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registrationAgent(@RequestBody RegistationDTO.setRegistrationDTO params) {
        setRegistration.execute(params.matricule(), params.trainingNumber());
    }
    
    @PostMapping("/status/done")
    @ResponseStatus(HttpStatus.OK)
    public void setDoneStatus(@RequestBody RegistationDTO.setChangeStatus  params) {
        doneTraining.execute(params.matricule(), params.registrationId());
    }

    @PostMapping("/status/failed")
    @ResponseStatus(HttpStatus.OK)
    public void setFailedStatus(@RequestBody RegistationDTO.setChangeStatus  params) {
        failedTraining.execute(params.registrationId());
    }

    @PostMapping("/status/cancel")
    @ResponseStatus(HttpStatus.OK)
    public void setCancelStatus(@RequestBody RegistationDTO.setChangeStatus  params) {
        cancelTraining.execute(params.registrationId());
    }

    
}
