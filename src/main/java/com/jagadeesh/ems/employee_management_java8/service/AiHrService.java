package com.ramakrishna.ems.employee_management_java8.service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.ramakrishna.ems.employee_management_java8.dao.EmployeeDAO;
import com.ramakrishna.ems.employee_management_java8.dto.AiRequest;
import com.ramakrishna.ems.employee_management_java8.dto.AiResponse;
import com.ramakrishna.ems.employee_management_java8.model.Employee;

/**
 * AI-powered HR Service.
 *
 * Provides two key features:
 * 1. Natural Language Querying — Translates English questions into SQL,
 *    executes them safely (read-only), and returns a human-readable answer.
 * 2. Performance Review Generation — Creates a professional review draft
 *    for a given employee using AI.
 */
@Service
public class AiHrService {

	@Value("${ai.api.key}")
	private String apiKey;

	@Value("${ai.api.url}")
	private String apiUrl;

	@Value("${ai.api.model}")
	private String model;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private EmployeeDAO employeeDAO;

	// ========================================================================
	// FEATURE 1: Natural Language Query ("Chat with HR Data")
	// ========================================================================

	/**
	 * Takes a plain English question about employee data, asks the AI to
	 * convert it to a safe SELECT SQL query, executes it, and returns
	 * a human-readable answer.
	 *
	 * @param userQuestion e.g. "What is the average salary in IT?"
	 * @return A human-friendly answer string
	 */
	public Map<String, Object> processNaturalLanguageQuery(String userQuestion) {

		// Step 1: Ask AI to generate a SQL query from the user's question
		String systemPrompt =
				"You are a SQL expert. You have access to a MySQL table called 'employees' with columns: " +
				"id (INT, primary key, auto_increment), name (VARCHAR), department (VARCHAR), salary (DOUBLE). " +
				"The user will ask a question in plain English. Your job is to respond with ONLY the SQL SELECT query " +
				"that answers their question. Do NOT include any explanation, markdown, or backticks. " +
				"IMPORTANT: Only generate SELECT queries. Never generate INSERT, UPDATE, DELETE, DROP, ALTER, or any " +
				"data-modifying statements. If the user asks to modify data, respond with: REFUSED";

		String sqlQuery = callAi(systemPrompt, userQuestion);

		// Safety check: refuse non-SELECT queries
		if (sqlQuery == null || sqlQuery.trim().isEmpty()) {
			return createResponse(userQuestion, "ERROR", "AI returned an empty response.");
		}

		String trimmedSql = sqlQuery.trim().toUpperCase();
		if (trimmedSql.startsWith("REFUSED") || !trimmedSql.startsWith("SELECT")) {
			return createResponse(userQuestion, sqlQuery,
					"Sorry, I can only answer read-only data questions. I cannot modify data.");
		}

		// Step 2: Execute the generated SQL safely (read-only)
		try {
			List<Map<String, Object>> results = employeeDAO.executeReadOnlyQuery(sqlQuery.trim());

			// Step 3: Ask AI to convert the raw results into a human-readable answer
			String answerPrompt =
					"The user asked: \"" + userQuestion + "\"\n" +
					"The SQL query executed was: " + sqlQuery + "\n" +
					"The database returned these results: " + results.toString() + "\n\n" +
					"Please provide a clear, friendly, human-readable answer to the user's original question " +
					"based on these results. Be concise.";

			String humanAnswer = callAi("You are a helpful HR data assistant.", answerPrompt);

			Map<String, Object> response = createResponse(userQuestion, sqlQuery, humanAnswer);
			response.put("rawData", results);
			return response;

		} catch (Exception e) {
			return createResponse(userQuestion, sqlQuery,
					"Error executing query: " + e.getMessage());
		}
	}

	// ========================================================================
	// FEATURE 2: Smart Performance Review Generator
	// ========================================================================

	/**
	 * Generates a professional performance review template for the given employee.
	 *
	 * @param employee The employee to generate a review for
	 * @return A structured performance review draft
	 */
	public String generatePerformanceReview(Employee employee) {
		String systemPrompt =
				"You are a professional HR manager. Generate a well-structured performance review template " +
				"for the employee described below. Include sections for: " +
				"1) Employee Summary, 2) Key Strengths, 3) Areas for Improvement, " +
				"4) Goals for Next Quarter, 5) Overall Rating (out of 5). " +
				"Make it professional, constructive, and tailored to their department. " +
				"Use a warm but professional tone.";

		String userPrompt =
				"Employee Details:\n" +
				"- Name: " + employee.getName() + "\n" +
				"- Department: " + employee.getDepartment() + "\n" +
				"- Salary: $" + String.format("%.2f", employee.getSalary()) + "\n" +
				"- Employee ID: " + employee.getId();

		return callAi(systemPrompt, userPrompt);
	}

	// ========================================================================
	// FEATURE 3: Salary Recommendation
	// ========================================================================

	/**
	 * Provides an AI-powered salary recommendation based on the employee's
	 * role, department, and current salary compared to department averages.
	 *
	 * @param employee        The employee to analyze
	 * @param departmentAvg   The average salary in their department
	 * @return AI recommendation as a string
	 */
	public String getSalaryRecommendation(Employee employee, Double departmentAvg) {
		String systemPrompt =
				"You are a compensation analyst AI. Provide a brief, data-driven salary recommendation " +
				"based on the employee's current salary vs their department average. " +
				"Include: 1) Current standing (above/below/at average), 2) Recommended adjustment percentage, " +
				"3) Justification. Be concise — max 4-5 sentences.";

		String userPrompt =
				"Employee: " + employee.getName() + "\n" +
				"Department: " + employee.getDepartment() + "\n" +
				"Current Salary: $" + String.format("%.2f", employee.getSalary()) + "\n" +
				"Department Average Salary: $" + String.format("%.2f", departmentAvg);

		return callAi(systemPrompt, userPrompt);
	}

	// ========================================================================
	// Private Helpers
	// ========================================================================

	/**
	 * Calls the OpenAI-compatible chat completions API.
	 */
	private String callAi(String systemMessage, String userMessage) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(apiKey);

		List<AiRequest.Message> messages = Arrays.asList(
				new AiRequest.Message("system", systemMessage),
				new AiRequest.Message("user", userMessage)
		);

		AiRequest request = new AiRequest(model, messages, 0.3);
		HttpEntity<AiRequest> entity = new HttpEntity<>(request, headers);

		try {
			AiResponse response = restTemplate.postForObject(apiUrl, entity, AiResponse.class);
			if (response != null) {
				return response.getFirstContent();
			}
			return "No response from AI service.";
		} catch (Exception e) {
			return "AI service error: " + e.getMessage();
		}
	}

	/**
	 * Helper to create a standardized response map.
	 */
	private Map<String, Object> createResponse(String question, String sql, String answer) {
		Map<String, Object> result = new java.util.LinkedHashMap<>();
		result.put("question", question);
		result.put("generatedSQL", sql);
		result.put("answer", answer);
		return result;
	}
}
