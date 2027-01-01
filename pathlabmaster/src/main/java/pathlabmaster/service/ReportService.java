package pathlabmaster.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import pathlabmaster.dao.ParameterMasterRepository;
import pathlabmaster.dao.ParameterRangeMasterRepository;
import pathlabmaster.dao.PatientFilterRequest;
import pathlabmaster.dao.PatientMasterRepository;
import pathlabmaster.dao.ReportMasterRepository;
import pathlabmaster.dao.TestMasterRepository;
import pathlabmaster.pojo.ParameterDetails;
import pathlabmaster.pojo.ParameterMaster;
import pathlabmaster.pojo.ParameterRange;
import pathlabmaster.pojo.ParameterRangeMaster;
import pathlabmaster.pojo.PatientMaster;
import pathlabmaster.pojo.ReportMaster;
import pathlabmaster.pojo.ReportMasterResponse;
import pathlabmaster.pojo.ReportRegistrationRequest;
import pathlabmaster.pojo.TestMaster;
import pathlabmaster.utility.Response;
import pathlabmaster.utility.ResponseStatus;
import pathlabmaster.utility.Utility;

@Service
public class ReportService implements IReportService {

	@Autowired
	private ReportMasterRepository reportMasterRepo;
	@Autowired
	private ParameterMasterRepository parameterRepo;
	@Autowired
	private PatientMasterRepository patientMasterRepo;
	@Autowired
	private TestMasterRepository testRepo;
	@Autowired
	private ParameterRangeMasterRepository parameterRengeRepo;

	@Override
	public Response registerReport(ReportRegistrationRequest reportRegistrationRequest) throws JsonMappingException, JsonProcessingException {
		ReportMaster reportMaster = new ReportMaster();
		ReportMaster reportMasterExisting = reportMasterRepo.findByPatientIdAndLabId(reportMaster.getPatientId(),reportMaster.getLabId());
		if (reportMasterExisting != null) {
			return new Response(ResponseStatus.success, 1, "Report Registration successfully", reportMasterExisting);
		}
		reportMaster.setReportId(Utility.generateId());
		reportMaster.setUpdatedAt(Utility.getCurrentTime());
		reportMaster.setCreatedAt(Utility.getCurrentTime());
		reportMaster.setCreatedBy(reportRegistrationRequest.getUserId());
		reportMaster.setUpdatedBy(reportRegistrationRequest.getUserId());
		reportMaster.setLabId(reportRegistrationRequest.getLabId());
		reportMaster.setPatientId(reportRegistrationRequest.getPatientId());
		Map<String, Map<String, String>> pendingTest1 = new HashMap<>();
		Map<String, Map<String, String>> completedTest1 = new HashMap<>();
		reportMaster.setCompletedTest1(completedTest1);
		Map<String, String>parameterList1= new HashMap<>();
		Map<String, Map<String, Integer>> reportStatus1 = new HashMap<>();
		Map<String, Integer> status1 = new HashMap<>();
		
		Map<String, Integer> reportNames = new HashMap<>();
		for (TestMaster test : reportRegistrationRequest.getTestList()) {
			status1 = new HashMap<>();
			status1.put("a", 0);
			status1.put("p", 0);
			status1.put("s", 0);
			status1.put("i", Boolean.TRUE.equals(test.getIsImageUploadEnable())?1:0);
			parameterList1= new HashMap<>();
			List<ParameterMaster> parameterMasterList = parameterRepo.findByParameterIdIn(Utility.getIds(test.getParameterList()));
			for(ParameterMaster parameter : parameterMasterList) {
				String value = (parameter.getValue() + "|" +(parameter.getIsBold() != null && parameter.getIsBold() ? "1" : "0"));
				 parameterList1.put(String.valueOf(parameter.getSequence()),value);
			}
			reportStatus1.put(test.getTestName()+"_"+String.valueOf(test.getTestId()), status1);
			pendingTest1.put(test.getTestName()+"_"+String.valueOf(test.getTestId()), parameterList1);
			reportNames.put(test.getTestName(),test.getTestCharges());
		}
		reportMaster.setReportNameList(reportNames);
		reportMaster.setStatus1(reportStatus1);
		reportMaster.setPendingTest1(pendingTest1);
		ReportMaster savedReport = reportMasterRepo.save(reportMaster);
		System.out.println(savedReport.getReportId()); 
		return new Response(ResponseStatus.success, 1, "Report Registration successfully", savedReport);
	}


	@Override
	public Response saveReportDetails(ReportMaster reportMaster) {
		ReportMaster reportMasterExisting = reportMasterRepo.findByPatientIdAndLabId(reportMaster.getPatientId(),reportMaster.getLabId());
		reportMasterExisting.setPendingTest1(Utility.convertReportDataForDB(reportMaster.getPendingTest()));
		reportMasterExisting.setCompletedTest1(Utility.convertReportDataForDB(reportMaster.getCompletedTest()));
		reportMasterExisting.setStatus1(Utility.convertStatusDataForDB(reportMaster.getStatus()));
		reportMasterExisting.setUpdatedAt(Utility.getCurrentTime());
		reportMasterExisting.setUpdatedBy(reportMaster.getUpdatedBy());
		ReportMaster savedReport = reportMasterRepo.save(reportMasterExisting);
		System.out.println(savedReport.getReportId()); 
		return new Response(ResponseStatus.success, 1, "Report Save successfully", savedReport);
	}

	

	@Override
	public Response addReport(ReportRegistrationRequest reportRegistrationRequest)throws JsonMappingException, JsonProcessingException {
		ReportMaster reportMaster = reportMasterRepo.findByPatientId(reportRegistrationRequest.getPatientId());
		Map<String, Map<String, String>> pendingReportsExisting1 = reportMaster.getPendingTest1();
		Map<String, Integer> status1 = new HashMap<>();
		Map<String, String>parameterList1= new HashMap<>();
		Map<String, Map<String, Integer>> reportStatus1 = reportMaster.getStatus1();
		
		Map<String,Integer> reportNames = reportMaster.getReportNameList();
		for(TestMaster test : reportRegistrationRequest.getTestList()) {
			status1 = new HashMap<>();
			status1.put("a", 0);
			status1.put("p", 0);
			status1.put("s", 0);
			status1.put("i", Boolean.TRUE.equals(test.getIsImageUploadEnable())?1:0);
			List<ParameterMaster> parameterMasterList = parameterRepo.findByParameterIdIn(Utility.getIds(test.getParameterList()));
			for(ParameterMaster parameter : parameterMasterList) {
				 parameterList1.put(String.valueOf(parameter.getSequence()),parameter.getValue() + "|" +(parameter.getIsBold() != null && parameter.getIsBold() ? "1" : "0"));
			}
			reportStatus1.put(test.getTestName()+"_"+String.valueOf(test.getTestId()), status1);
			pendingReportsExisting1.put(test.getTestName()+"_"+String.valueOf(test.getTestId()), parameterList1);
			reportNames.put(test.getTestName(),test.getTestCharges());
		}
		reportMaster.setReportNameList(reportNames);
		reportMaster.setStatus1(reportStatus1);
		reportMaster.setPendingTest1(pendingReportsExisting1);
		ReportMaster savedReport = reportMasterRepo.save(reportMaster);
		System.out.println(savedReport.getReportId()); 
		return new Response(ResponseStatus.success, 1, "Add Repors successfully", savedReport);
	}


	@Override
	public Response getPendingReportsByPatientIdAndLabId(Long patientId, Long labId) throws JsonMappingException, JsonProcessingException {
		ReportMaster reportMaster = convertReportMasterForUI(reportMasterRepo.findByPatientIdAndLabId(patientId, labId));
		PatientMaster patientMaster = patientMasterRepo.findByPatientIdAndLabId(patientId, labId);
		if (patientMaster != null && reportMaster != null) {
			ReportMasterResponse reportMasterResponse = new ReportMasterResponse(patientMaster, reportMaster);
			return new Response(ResponseStatus.success, 1, "Get Reports successfully", reportMasterResponse);
		} else {
			return new Response(ResponseStatus.failure, 0, "Reports not yet Register", null);
		}
	}


	@Override
	public Response getPendingReportsByLabId(Long labId) {
		String today = Utility.getTodayDate();
		List<ReportMasterResponse> reportMasterResponseList = new ArrayList<>();
		List<ReportMaster> reportMasterList =reportMasterRepo.findByLabIdAndCreatedAtStartingWith(labId,today);
		List<PatientMaster> patientMaster = patientMasterRepo.findByLabIdAndCreatedAtStartingWith(labId,today);
		Map<Long, PatientMaster> patientMap = patientMaster.stream().collect(Collectors.toMap(PatientMaster::getPatientId,patient -> patient));
		for(ReportMaster reportMaster:reportMasterList) {
			
			
			List<ParameterDetails> list = new ArrayList<>();
				if (reportMaster.getPendingTest1() != null && !reportMaster.getPendingTest1().isEmpty()) {
				Map<String, List<ParameterDetails>> tempPendigTest = new HashMap<>();
				for(String test: reportMaster.getPendingTest1().keySet()) {
					tempPendigTest.put(test, list);
				}
				reportMaster.setPendingTest(tempPendigTest);
			}
			if (reportMaster.getCompletedTest1() != null && !reportMaster.getCompletedTest1().isEmpty()) {
				Map<String, List<ParameterDetails>> tempCompletedTest = new HashMap<>();
				for(String test: reportMaster.getCompletedTest1().keySet()) {
					tempCompletedTest.put(test, list);
				}
				reportMaster.setCompletedTest(tempCompletedTest);
			}
			if (reportMaster.getPendingTest() != null && !reportMaster.getPendingTest().isEmpty() && patientMap.containsKey(reportMaster.getPatientId())) {
				reportMasterResponseList.add(new ReportMasterResponse(patientMap.get(reportMaster.getPatientId()),reportMaster));
			}
		}
		return new Response(ResponseStatus.success, 1, "Get Reports successfully", reportMasterResponseList);
	}

	@SuppressWarnings("deprecation")
	@Override
	public ReportMaster convertReportMasterForUI(ReportMaster reportMaster)
			throws JsonMappingException, JsonProcessingException {

		if (reportMaster != null) {

			// =========================================================
			// Collect Test IDs
			// =========================================================
			List<Long> testIds = new ArrayList<>();

			if (reportMaster.getPendingTest1() != null && !reportMaster.getPendingTest1().isEmpty()) {

				for (String key : reportMaster.getPendingTest1().keySet()) {
					testIds.add(Long.valueOf(key.substring(key.lastIndexOf("_") + 1)));
				}
			}

			if (reportMaster.getCompletedTest1() != null && !reportMaster.getCompletedTest1().isEmpty()) {

				for (String key : reportMaster.getCompletedTest1().keySet()) {
					testIds.add(Long.valueOf(key.substring(key.lastIndexOf("_") + 1)));
				}
			}

			// =========================================================
			// Fetch Test Master Data
			// =========================================================
			List<TestMaster> testMasterList = testRepo.findByTestIdIn(testIds);

			Map<Long, TestMaster> testMasterMap = new HashMap<>(Math.max(16, testMasterList.size() * 2));

			List<Long> parameterIds = new ArrayList<>();

			for (TestMaster test : testMasterList) {

				testMasterMap.put(test.getTestId(), test);

				String parameterList = test.getParameterList();

				if (parameterList != null && !parameterList.isBlank()) {
					parameterIds.addAll(Utility.getIds(parameterList));
				}
			}

			// =========================================================
			// Fetch Parameter Master Data
			// =========================================================
			List<ParameterMaster> parameterMasterList = parameterRepo.findByParameterIdIn(parameterIds);

			Map<Long, ParameterMaster> parameterMasterMap = new HashMap<>(Math.max(16, parameterMasterList.size() * 2));

			List<ParameterRangeMaster> parameterRangeList = parameterRengeRepo.findByTestIdIn(testIds);
			Map<Long, Map<String, ParameterRange>> allParameterRangeList = new HashMap<>();
			for(ParameterRangeMaster parameterRange : parameterRangeList) {
				allParameterRangeList.putAll(parameterRange.getReffrenceRange());
			}
			
			PatientMaster patientDetails = patientMasterRepo.findByPatientId(reportMaster.getPatientId());
			String rangeObject = "";
			if(patientDetails.getPrefix().toLowerCase().contains("baby")) {
				rangeObject="baby";
			}else if(patientDetails.getGender().equalsIgnoreCase("male")) {
				rangeObject="male";
			}else {
				rangeObject="female";
			}
			
			for (ParameterMaster parameter : parameterMasterList) {
				if(allParameterRangeList.containsKey(String.valueOf(parameter.getParameterId()))) {
					Map<String, ParameterRange> rangeDetails = allParameterRangeList.get(String.valueOf(parameter.getParameterId()));
					if (rangeDetails.containsKey(rangeObject)) {
						ParameterRange range = rangeDetails.get(rangeObject);
						parameter.setUpperRange(range.getUpper() != null ? range.getUpper() : parameter.getUpperRange());

						parameter.setLowerRange(range.getLower() != null ? range.getLower() : parameter.getLowerRange());

						parameter.setParameterRange(range.getRange() != null && !range.getRange().isBlank() ? range.getRange(): parameter.getParameterRange());

					}
				}
				parameterMasterMap.put(parameter.getParameterId(), parameter);
			}

			// =========================================================
			// Convert Pending Tests
			// =========================================================
			if (reportMaster.getPendingTest1() != null && !reportMaster.getPendingTest1().isEmpty()) {

				reportMaster.setPendingTest(convertReportMasterDataForUI(reportMaster.getPendingTest1(), testMasterMap,
						parameterMasterMap));
			}

			// =========================================================
			// Convert Completed Tests
			// =========================================================
			if (reportMaster.getCompletedTest1() != null && !reportMaster.getCompletedTest1().isEmpty()) {

				reportMaster.setCompletedTest(convertReportMasterDataForUI(reportMaster.getCompletedTest1(),
						testMasterMap, parameterMasterMap));
			}

			// =========================================================
			// Convert Status
			// =========================================================
			if (reportMaster.getStatus1() != null && !reportMaster.getStatus1().isEmpty()) {

				reportMaster.setStatus(convertStatusDataForUI(reportMaster.getStatus1()));
			}
		}

		return reportMaster;
	}

	private Map<String, Map<String, Boolean>> convertStatusDataForUI(Map<String, Map<String, Integer>> status1) {

		Map<String, Map<String, Boolean>> updatedStatusData = new HashMap<>(Math.max(16, status1.size() * 2));

		for (Map.Entry<String, Map<String, Integer>> entry : status1.entrySet()) {

			String testName = entry.getKey();
			Map<String, Integer> statusData = entry.getValue();

			Map<String, Boolean> status = new HashMap<>(8);

			status.put("isApproved", statusData.get("a") == 1);

			status.put("isPrinted", statusData.get("p") == 1);

			status.put("isSaved", statusData.get("s") == 1);

			status.put("isImageUploadEnable", statusData.get("i") == 1);

			updatedStatusData.put(testName, status);
		}

		return updatedStatusData;
	}

	private Map<String, List<ParameterDetails>> convertReportMasterDataForUI(Map<String, Map<String, String>> testList,
			Map<Long, TestMaster> testMasterMap, Map<Long, ParameterMaster> parameterMasterMap)
			throws JsonMappingException, JsonProcessingException {

		Map<String, List<ParameterDetails>> testDataForUi = new HashMap<>(Math.max(16, testList.size() * 2));

		for (Map.Entry<String, Map<String, String>> testEntry : testList.entrySet()) {

			String test = testEntry.getKey();
			Map<String, String> testParameterData = testEntry.getValue();

			// =========================================================
			// Get Test Master
			// =========================================================
			int lastUnderscoreIndex = test.lastIndexOf("_");

			Long testId = Long.parseLong(test.substring(lastUnderscoreIndex + 1));

			TestMaster testStructureData = testMasterMap.get(testId);

			// =========================================================
			// Get Parameter IDs
			// =========================================================
			List<Long> parameterListOriginal = Utility.getIds(testStructureData.getParameterList());

			List<ParameterDetails> parameterList = new ArrayList<>(parameterListOriginal.size());

			// =========================================================
			// Convert Parameters
			// =========================================================
			for (Long parameterId : parameterListOriginal) {

				ParameterMaster parameter = parameterMasterMap.get(parameterId);

				String value = testParameterData.get(String.valueOf(parameter.getSequence()));

				String[] parts = value.split("\\|", -1);

				String actualValue = parts[0];

				boolean boldValue = parts[1].equals("1");

				parameterList.add(new ParameterDetails(parameter.getParameterName(), actualValue,
						parameter.getSequence(), parameter.getDataType(), parameter.getUnit(), parameter.getFormula(),
						parameter.getUpperRange(), parameter.getLowerRange(), boldValue, parameter.getIsNameBold(),
						parameter.getIsDescriptionParameter(), parameter.getPosition(), parameter.getParameterRange(),
						parameter.getIsValueRequired(), parameter.getLineCount(), parameter.getIsValueDiscription()));
			}

			testDataForUi.put(test, parameterList);
		}

		return testDataForUi;
	}


//currently not using
	@Override
	public Response getReportsListByLabId(Long labId) {
		String today = Utility.getTodayDate();
		List<ReportMasterResponse> reportMasterResponseList = new ArrayList<>();
		List<ReportMaster> reportMasterList =reportMasterRepo.findByLabIdAndCreatedAtStartingWith(labId,today);
		List<PatientMaster> patientMaster = patientMasterRepo.findByLabIdAndCreatedAtStartingWith(labId,today);
		Map<Long, PatientMaster> patientMap = patientMaster.stream().collect(Collectors.toMap(PatientMaster::getPatientId,patient -> patient));
		for(ReportMaster reportMaster:reportMasterList) {
			List<ParameterDetails> list = new ArrayList<>();
			if (reportMaster.getPendingTest1() != null && !reportMaster.getPendingTest1().isEmpty()) {
			Map<String, List<ParameterDetails>> tempPendigTest = new HashMap<>();
			for(String test: reportMaster.getPendingTest1().keySet()) {
				tempPendigTest.put(test, list);
			}
			reportMaster.setPendingTest(tempPendigTest);
		}
		if (reportMaster.getCompletedTest1() != null && !reportMaster.getCompletedTest1().isEmpty()) {
			Map<String, List<ParameterDetails>> tempCompletedTest = new HashMap<>();
			for(String test: reportMaster.getCompletedTest1().keySet()) {
				tempCompletedTest.put(test, list);
			}
			reportMaster.setPendingTest(tempCompletedTest);
		}
			
			if(patientMap.containsKey(reportMaster.getPatientId())) {
				reportMasterResponseList.add(new ReportMasterResponse(patientMap.get(reportMaster.getPatientId()),reportMaster));
			}
		}
		return new Response(ResponseStatus.success, 1, "Get Reports successfully", reportMasterResponseList);
	}


	@Override
	public Response getReportsByFilter(PatientFilterRequest patientFilterRequest) {
		List<ReportMasterResponse> reportMasterResponseList = new ArrayList<>();
		List<ReportMaster> reportMasterList = reportMasterRepo.filterReports(patientFilterRequest.getLabId(),
				patientFilterRequest.getFromDate(), patientFilterRequest.getToDate(),
				patientFilterRequest.getPatientId());
		List<PatientMaster> patientMaster = patientMasterRepo.filterPatients(patientFilterRequest.getLabId(),
				patientFilterRequest.getFromDate(), patientFilterRequest.getToDate(),
				patientFilterRequest.getFirstName(), patientFilterRequest.getLastName(),
				patientFilterRequest.getPatientId(), patientFilterRequest.getDoctorName(),
				patientFilterRequest.getDoctorId());
		for (ReportMaster reportMaster : reportMasterList) {
			List<ParameterDetails> list = new ArrayList<>();
			if (reportMaster.getPendingTest1() != null && !reportMaster.getPendingTest1().isEmpty()) {
				Map<String, List<ParameterDetails>> tempPendigTest = new HashMap<>();
				for (String test : reportMaster.getPendingTest1().keySet()) {
					tempPendigTest.put(test, list);
				}
				reportMaster.setPendingTest(tempPendigTest);
			}
			if (reportMaster.getCompletedTest1() != null && !reportMaster.getCompletedTest1().isEmpty()) {
				Map<String, List<ParameterDetails>> tempCompletedTest = new HashMap<>();
				for (String test : reportMaster.getCompletedTest1().keySet()) {
					tempCompletedTest.put(test, list);
				}
				reportMaster.setPendingTest(tempCompletedTest);
			}
			reportMaster.setStatus(convertStatusDataForUI(reportMaster.getStatus1()));
		}
//		Map<Long, PatientMaster> patientMap = patientMaster.stream().collect(Collectors.toMap(PatientMaster::getPatientId,patient -> patient));
			Map<Long, ReportMaster> reportMap = reportMasterList.stream()
					.collect(Collectors.toMap(ReportMaster::getPatientId, report -> report));
			for (PatientMaster patient : patientMaster) {
				if (reportMap.containsKey(patient.getPatientId())) {
					reportMasterResponseList
							.add(new ReportMasterResponse(patient, reportMap.get(patient.getPatientId())));
				}
//				else {
//				reportMasterResponseList.add(new ReportMasterResponse(patient));
//			}
			}
		
		return new Response(ResponseStatus.success, 1, "Get Reports successfully", reportMasterResponseList);
		
	}


	@Override
	public void updateReportStatus(ReportMaster reportDetails, String reportIds) {
		Map<String, Map<String, Integer>> status = reportDetails.getStatus1();
		for (Map.Entry<String, Map<String, Integer>> outerEntry : status.entrySet()) {
			String key = outerEntry.getKey();
			if(reportIds.contains(key.substring(key.lastIndexOf("_") + 1))) {
				 Map<String, Integer> innerMap = outerEntry.getValue();
				 innerMap.put("p", 1);
			}
		}
		reportDetails.setStatus1(status);
		reportMasterRepo.save(reportDetails);
	}
	
}
