package com.ramakrishna.ems.employee_management_java8.util;

import com.ramakrishna.ems.employee_management_java8.model.Employee;

@FunctionalInterface
public interface EmployeePredicate {
	boolean test(Employee employee);

	default void printMessage() {
		System.out.println("Java 8 Default Method.");
	}
}
