package com.ramakrishna.ems.employee_management_java8.util;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.ramakrishna.ems.employee_management_java8.model.Employee;

public class EmployeeUtil {
// FILTER using Lambda
	public static List<Employee> filterEmployees(List<Employee> employees, EmployeePredicate predicate) {
		return employees.stream().filter(predicate::test).collect(Collectors.toList());
	}

	// SORT using Streams
	public static List<Employee> sortBySalary(List<Employee> employees) {
		return employees.stream().sorted(Comparator.comparing(Employee::getSalary)).collect(Collectors.toList());
	}

	// Method Reference
	public static void printEmployees(List<Employee> employees) {
		employees.forEach(System.out::println);
	}
}
