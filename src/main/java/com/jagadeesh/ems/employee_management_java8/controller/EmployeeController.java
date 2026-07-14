package com.ramakrishna.ems.employee_management_java8.controller;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ramakrishna.ems.employee_management_java8.model.Employee;
import com.ramakrishna.ems.employee_management_java8.service.EmployeeService;

@RestController
@RequestMapping("/employees")
public class EmployeeController {
	@Autowired
	private EmployeeService employeeService;

	// CREATE
	@PostMapping
	public String addEmployee(@RequestBody Employee employee) throws ExecutionException, InterruptedException {
		return employeeService.addEmployee(employee).get();
	}

	// READ
	@GetMapping
	public List<Employee> getAllEmployees() {
		return employeeService.getEmployees();
	}

	// READ BY ID
	@GetMapping("/{id}")
	public Optional<Employee> getEmployee(@PathVariable Integer id) {
		return employeeService.getEmployeeById(id);
	}

	// FILTER
	@GetMapping("/high-salary")
	public List<Employee> highSalaryEmployees() {
		return employeeService.getHighSalaryEmployees();
	}

	// SORT
	@GetMapping("/sorted")
	public List<Employee> sortedEmployees() {
		return employeeService.sortEmployeesBySalary();
	}

	// UPDATE
	@PutMapping("/{id}")
	public String updateSalary(@PathVariable Integer id, @RequestParam Double salary) {
		return employeeService.updateSalary(id, salary);
	}

	// DELETE
	@DeleteMapping("/{id}")
	public String deleteEmployee(@PathVariable Integer id) {
		return employeeService.deleteEmployee(id);
	}

}
