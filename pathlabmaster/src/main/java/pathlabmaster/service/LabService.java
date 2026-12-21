package pathlabmaster.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import pathlabmaster.dao.ClientConfigRepository;
import pathlabmaster.dao.LabMasterRepository;
import pathlabmaster.dao.UserMasterRepository;
import pathlabmaster.pojo.ClientConfig;
import pathlabmaster.pojo.LabMaster;
import pathlabmaster.pojo.LabRegistrationInput;
import pathlabmaster.pojo.UserMaster;
import pathlabmaster.utility.Response;
import pathlabmaster.utility.ResponseStatus;
import pathlabmaster.utility.Utility;

@Service
public class LabService implements ILabService {

	@Autowired
	private LabMasterRepository labRepo;
	@Autowired
	private UserMasterRepository userRepo;
	@Autowired
	private ObjectMapper objectMapper;
	@Autowired
	private ClientConfigRepository ClientConfigRepo;
	
	@Override
	public Response createLab(LabMaster labDetails) {
		labDetails.setLabId(Utility.generateId());
		labDetails.setUpdatedAt(Utility.getCurrentTime());
		labDetails.setCreatedAt(Utility.getCurrentTime());
		LabMaster savedLab = labRepo.save(labDetails);
		System.out.println(savedLab.getLabId()); 
		return new Response(ResponseStatus.success, 1, "Lab created successfully", savedLab);
	}

	@Override
	public Response updateLab(LabMaster labDetails) {
		labDetails.setUpdatedAt(Utility.getCurrentTime());
		LabMaster savedLab = labRepo.save(labDetails);
		System.out.println(savedLab.getLabId()); 
		return new Response(ResponseStatus.success, 1, "Lab Update successfully", savedLab);
	}
	
	@Override
	public Response getLab(LabMaster labDetails) {
		Optional<LabMaster> optionalLab = labRepo.findById(labDetails.getLabId());
		LabMaster Lab = null;
		if (optionalLab.isPresent()) {
		    Lab = optionalLab.get();
		} else {
		    throw new RuntimeException("Lab not found");
		}
		return new Response(ResponseStatus.success, 1, "Get Lab successfully", Lab);
	}

	@Override
	public Response getLabList() {
		List<LabMaster> LabList = labRepo.findAll();
		return new Response(ResponseStatus.success, 1, "Get Lab List successfully", LabList);
	}

	@Override
	public Response deleteLab(LabMaster labDetails) {
		Optional<LabMaster> optionalLab = labRepo.findById(labDetails.getLabId());
		LabMaster Lab = null;
		if (optionalLab.isPresent()) {
		    Lab = optionalLab.get();
		} else {
		    throw new RuntimeException("Lab not found");
		}
		labRepo.deleteById(labDetails.getLabId());
		return new Response(ResponseStatus.success, 1, "Delete Lab successfully", Lab);
	}

	@Override
	public Response registerLab(LabRegistrationInput labDetailsInput) throws JsonMappingException, JsonProcessingException {
		if(!userExist(labDetailsInput)) {
			//lab creation
			LabMaster labDetails = new LabMaster(labDetailsInput);
			labDetails .setLabId(Utility.generateId());
			labDetails.setUpdatedAt(Utility.getCurrentTime());
			labDetails.setCreatedAt(Utility.getCurrentTime());
			LabMaster savedLab = labRepo.save(labDetails);
			labDetailsInput.setLabId(savedLab.getLabId());
			System.out.println(savedLab.getLabId()); 
			
			
			//User creation
			UserMaster userDetails = new UserMaster(labDetailsInput);
			userDetails.setUserId(Utility.generateId());
			userDetails.setUpdatedAt(Utility.getCurrentTime());
			userDetails.setCreatedAt(Utility.getCurrentTime());
			UserMaster savedUser = userRepo.save(userDetails);
			System.out.println(savedUser.getUserId()); 
			
			//config creation
			String jsonString = "{\"labId\":20261221111301811,\"testKeys\":{\"Complete Blood Count (CBC)\":[\"WBC\",\"LYMPH%\",\"GRAN%\",\"HGB\",\"RBC\",\"HCT\",\"RDW-CV\",\"RDW-SD\",\"PLT\",\"MPV\",\"PDW\"],\"HAEMOGRAM ON CELL COUNTER (CBC)\":[\"WBC\",\"LYMPH%\",\"GRAN%\",\"HGB\",\"RBC\",\"HCT\",\"RDW-CV\",\"PLT\"]},\"reportTopSpace\":150,\"reportBottomSpace\":130,\"qrCodeHorizantalPosition\":1,\"qrCodeVerticalPosition\":2,\"columnCount\":1,\"testKeyMapping\":{\"Complete Blood Count (CBC)\":{\"MCH\":\"MCH\",\"MCV\":\"MCV\",\"MPV\":\"MPV\",\"PDW\":\"PDW\",\"MCHC\":\"MCHC\",\"RDW -CV \":\"RDW-CV\",\"RDW -SD \":\"RDW-SD\",\"RBC COUNT\":\"RBC\",\"Neutrophil\":\"GRAN%\",\"HAEMOGLOBIN\":\"HGB\",\"Lymphocytes\":\"LYMPH%\",\"Platelet Count\":\"PLT\",\"Total WBC count\":\"WBC\",\"PACKED CELL VOLUME (PCV)\":\"HCT\"},\"HAEMOGRAM ON CELL COUNTER (CBC)\":{\"MCH\":\"MCH\",\"MCV\":\"MCV\",\"MCHC\":\"MCHC\",\"RDW -CV \":\"RDW-CV\",\"RBC COUNT\":\"RBC\",\"Neutrophil\":\"GRAN%\",\"HAEMOGLOBIN\":\"HGB\",\"Lymphocytes\":\"LYMPH%\",\"Platelet Count\":\"PLT\",\"Total WBC count\":\"WBC\",\"PACKED CELL VOLUME (PCV)\":\"HCT\"}},\"createdBy\":101,\"updatedBy\":101,\"createdAt\":\"2026-09-15 14:41:25\",\"updatedAt\":\"2026-09-16 19:31:41\",\"qrCodeRequired\":true}";
			ClientConfig config = objectMapper.readValue(
	                jsonString,
	                ClientConfig.class
	        );
			config.setLabId(savedLab.getLabId());
			config.setConfigId(Utility.generateId());
			config.setUpdatedAt(Utility.getCurrentTime());
			config.setCreatedAt(Utility.getCurrentTime());
			ClientConfig savedClientConfig = ClientConfigRepo.save(config);
			System.out.println(savedClientConfig.getConfigId()); 
			return new Response(ResponseStatus.success, 1, "Lab Registratin successfully", savedLab);
		}else {
			return new Response(ResponseStatus.failure, 1, "User Name Already Used", labDetailsInput);
		}
	}
	
	public boolean userExist(LabRegistrationInput userDetails) {
		Optional<UserMaster> optionalUser = userRepo.findByUserNameAndPassword(userDetails.getUserName(),userDetails.getPassword());
		if (optionalUser.isPresent()) {
		    UserMaster user = optionalUser.get();
		    return true;
		} else {
			return false;
		}
	}
	
}
