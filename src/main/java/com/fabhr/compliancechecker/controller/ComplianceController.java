package com.fabhr.compliancechecker.controller;

import com.fabhr.compliancechecker.dto.ComplianceResponseDTO;
import com.fabhr.compliancechecker.entity.HrComplianceAudit;
import com.fabhr.compliancechecker.repository.HrComplianceRepository;
import com.fabhr.compliancechecker.service.HrCompilanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

//import com.fabhr.compliancechecker.constants.ApiConstants;
//import com.fabhr.compliancechecker.dto.ComplianceCheckRequest;
//import com.fabhr.compliancechecker.dto.ComplianceCheckResponse;
//import com.fabhr.compliancechecker.dto.QuestionsResponse;
//import com.fabhr.compliancechecker.service.ComplianceService;


//@RestController
//@RequestMapping(ApiConstants.API_PREFIX)
//public class ComplianceController {
//
//	private final ComplianceService complianceService;
//
//	public ComplianceController(ComplianceService complianceService) {
//		this.complianceService = complianceService;
//	}
//
//	@GetMapping("/questions")
//	public QuestionsResponse getQuestions() {
//		return complianceService.getQuestions();
//	}
//
//	@PostMapping("/check")
//	public ComplianceCheckResponse check(@Valid @RequestBody ComplianceCheckRequest request) {
//		return complianceService.evaluate(request);
//	}
//}

@RestController
@RequestMapping("/api/hr-compliance")
@RequiredArgsConstructor
public class ComplianceController {

	private final HrComplianceRepository repository;
	private final HrCompilanceService service;

	@PostMapping("/audit")
	public ComplianceResponseDTO saveAudit(
			@RequestBody HrComplianceAudit audit
	) {

		repository.save(audit);

		return service.generateComplianceReport(audit);
	}

	@GetMapping("/report/{reportId}")
	public ComplianceResponseDTO getReport(
			@PathVariable Long reportId
	) {

		return service.getReport(reportId);
	}
}
