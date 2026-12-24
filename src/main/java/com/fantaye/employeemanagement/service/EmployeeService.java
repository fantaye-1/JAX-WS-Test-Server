package com.fantaye.employeemanagement.service;

import java.util.List;

import com.fantaye.employeemanagement.domain.Employee;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

/** SOAP contract for looking up, adding and removing employees. */
@WebService(name = "EmployeeService", targetNamespace = EmployeeService.NAMESPACE)
public interface EmployeeService {

	String NAMESPACE = "http://service.employeemanagement.fantaye.com/";

	@WebMethod
	Employee getEmployeeById(@WebParam(name = "id") String id) throws EmployeeNotFoundException;

	@WebMethod
	List<Employee> listEmployees();

	/**
	 * Adds a new employee. Id and name are trimmed; both are required and the id
	 * must not already be in use.
	 */
	@WebMethod
	Employee addEmployee(@WebParam(name = "id") String id, @WebParam(name = "name") String name)
			throws InvalidEmployeeException;

	/**
	 * Removes the employee with this id (trimmed) and returns the removed record.
	 */
	@WebMethod
	Employee deleteEmployee(@WebParam(name = "id") String id) throws EmployeeNotFoundException;
}
