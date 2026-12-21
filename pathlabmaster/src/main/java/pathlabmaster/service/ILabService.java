package pathlabmaster.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

import pathlabmaster.pojo.LabMaster;
import pathlabmaster.pojo.LabRegistrationInput;
import pathlabmaster.utility.Response;

public interface ILabService {

	Response createLab(LabMaster labDetails);

	Response updateLab(LabMaster labDetails);

	Response getLab(LabMaster labDetails);

	Response getLabList();

	Response deleteLab(LabMaster labDetails);

	Response registerLab(LabRegistrationInput labDetails) throws JsonMappingException, JsonProcessingException;

}
