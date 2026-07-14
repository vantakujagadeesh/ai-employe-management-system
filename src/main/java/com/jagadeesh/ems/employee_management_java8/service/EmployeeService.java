package com.ramakrishna.ems.employee_management_java8.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ramakrishna.ems.employee_management_java8.dao.EmployeeDAO;
import com.ramakrishna.ems.employee_management_java8.model.Employee;
import com.ramakrishna.ems.employee_management_java8.util.EmployeeUtil;

@Service
public class EmployeeService {

	@Autowired
	private EmployeeDAO employeeDAO;

	// ASYNC CREATE
	public CompletableFuture<String> addEmployee(Employee employee) {
		return CompletableFuture.supplyAsync(() -> {
			employeeDAO.save(employee);
			return "Employee Added at " + LocalDateTime.now();
		});
	}

	// GET ALL
	public List<Employee> getEmployees() {
		return employeeDAO.findAll();
	}

	// OPTIONAL
	public Optional<Employee> getEmployeeById(Integer id) {
		return employeeDAO.findById(id);
	}

	// STREAM FILTER
	public List<Employee> getHighSalaryEmployees() {
		return EmployeeUtil.filterEmployees(employeeDAO.findAll(), employee -> employee.getSalary() > 50000);
	}

	// SORT
	public List<Employee> sortEmployeesBySalary() {
		return EmployeeUtil.sortBySalary(employeeDAO.findAll());
	}

	// UPDATE

	public String updateSalary(Integer id, Double salary) {
		employeeDAO.update(id, salary);
		return "Employee Updated";
	}

	// DELETE

	public String deleteEmployee(Integer id) {
		employeeDAO.delete(id);
		return "Employee Deleted";
	}
}
