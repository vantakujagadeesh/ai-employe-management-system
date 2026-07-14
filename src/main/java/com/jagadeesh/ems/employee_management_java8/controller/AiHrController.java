package com.ramakrishna.ems.employee_management_java8.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ramakrishna.ems.employee_management_java8.dao.EmployeeDAO;
import com.ramakrishna.ems.employee_management_java8.model.Employee;
import com.ramakrishna.ems.employee_management_java8.service.AiHrService;

/**
 * REST Controller for AI-powered HR features.
 *
 * Endpoints:
 *   POST /api/ai/query                    — Natural Language Data Querying
 *   GET  /api/ai/employee/{id}/review     — Performance Review Generator
 *   GET  /api/ai/employee/{id}/salary-rec — Salary Recommendation
 *   GET  /api/ai/health                   — Health check for AI configuration
 */
@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiHrController {

	@Autowired
	private AiHrService aiHrService;

	@Autowired
	private EmployeeDAO employeeDAO;

	// ========================================================================
	// FEATURE 1: Natural Language Query
	// ========================================================================

	/**
	 * Accepts a plain English question and returns an AI-generated answer
	 * based on the employee database.
	 *
	 * Example Request Body:
	 * {
	 *   "question": "What is the average salary in the IT department?"
	 * }
	 */
	@PostMapping("/query")
	public ResponseEntity<Map<String, Object>> queryData(@RequestBody Map<String, String> request) {
		String question = request.get("question");

		if (question == null || question.trim().isEmpty()) {
			Map<String, Object> error = new LinkedHashMap<>();
			error.put("error", "Please provide a 'question' in the request body.");
			return ResponseEntity.badRequest().body(error);
		}

		Map<String, Object> result = aiHrService.processNaturalLanguageQuery(question);
		return ResponseEntity.ok(result);
	}

	// ========================================================================
	// FEATURE 2: Performance Review Generator
	// ========================================================================

	/**
	 * Generates an AI-powered performance review draft for the given employee.
	 *
	 * Example: GET /api/ai/employee/1/review
	 */
	@GetMapping("/employee/{id}/review")
	public ResponseEntity<?> generateReview(@PathVariable Integer id) {
		Optional<Employee> optionalEmployee = employeeDAO.findById(id);

		if (!optionalEmployee.isPresent()) {
			Map<String, String> error = new LinkedHashMap<>();
			error.put("error", "Employee not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}

		Employee employee = optionalEmployee.get();
		String review = aiHrService.generatePerformanceReview(employee);

		Map<String, Object> response = new LinkedHashMap<>();
		response.put("employeeId", employee.getId());
		response.put("employeeName", employee.getName());
		response.put("department", employee.getDepartment());
		response.put("performanceReview", review);

		return ResponseEntity.ok(response);
	}

	// ========================================================================
	// FEATURE 3: Salary Recommendation
	// ========================================================================

	/**
	 * Provides an AI-powered salary recommendation for the given employee
	 * based on their current salary vs department average.
	 *
	 * Example: GET /api/ai/employee/1/salary-rec
	 */
	@GetMapping("/employee/{id}/salary-rec")
	public ResponseEntity<?> salaryRecommendation(@PathVariable Integer id) {
		Optional<Employee> optionalEmployee = employeeDAO.findById(id);

		if (!optionalEmployee.isPresent()) {
			Map<String, String> error = new LinkedHashMap<>();
			error.put("error", "Employee not found with ID: " + id);
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
		}

		Employee employee = optionalEmployee.get();
		Double departmentAvg = employeeDAO.getDepartmentAverageSalary(employee.getDepartment());
		String recommendation = aiHrService.getSalaryRecommendation(employee, departmentAvg);

		Map<String, Object> response = new LinkedHashMap<>();
		response.put("employeeId", employee.getId());
		response.put("employeeName", employee.getName());
		response.put("currentSalary", employee.getSalary());
		response.put("departmentAverage", departmentAvg);
		response.put("recommendation", recommendation);

		return ResponseEntity.ok(response);
	}

	// ========================================================================
	// Health Check
	// ========================================================================

	/**
	 * Simple health check to verify the AI endpoints are reachable.
	 */
	@GetMapping("/health")
	public ResponseEntity<Map<String, String>> healthCheck() {
		Map<String, String> status = new LinkedHashMap<>();
		status.put("status", "AI HR Service is running");
		status.put("endpoints", "POST /api/ai/query, GET /api/ai/employee/{id}/review, GET /api/ai/employee/{id}/salary-rec");
		return ResponseEntity.ok(status);
	}
}
