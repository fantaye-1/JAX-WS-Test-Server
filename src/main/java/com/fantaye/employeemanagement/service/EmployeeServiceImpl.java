package com.fantaye.employeemanagement.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.fantaye.employeemanagement.domain.Employee;

import jakarta.jws.WebService;

/** In-memory implementation of {@link EmployeeService}. */
@WebService(
		endpointInterface = "com.fantaye.employeemanagement.service.EmployeeService",
		serviceName = "EmployeeService",
		portName = "EmployeeServicePort",
		targetNamespace = EmployeeService.NAMESPACE)
public class EmployeeServiceImpl implements EmployeeService {

	private final Map<String, Employee> employees = new ConcurrentHashMap<>();

	/** Starts with a small set of sample employees. */
	public EmployeeServiceImpl() {
		this(List.of(
				new Employee("1", "Abrham Fantaye"),
				new Employee("2", "Sara Kebede"),
				new Employee("3", "Daniel Tesfaye")));
	}

	public EmployeeServiceImpl(Collection<Employee> initial) {
		for (Employee e : initial) {
			employees.put(e.getId(), e);
		}
	}

	@Override
	public Employee getEmployeeById(String id) throws EmployeeNotFoundException {
		if (id == null || id.isBlank()) {
			throw new EmployeeNotFoundException("Employee id is required");
		}
		Employee employee = employees.get(id.trim());
		if (employee == null) {
			throw new EmployeeNotFoundException("No employee with id " + id);
		}
		return employee;
	}

	@Override
	public Employee addEmployee(String id, String name) throws InvalidEmployeeException {
		if (id == null || id.isBlank()) {
			throw new InvalidEmployeeException("Employee id is required");
		}
		if (name == null || name.isBlank()) {
			throw new InvalidEmployeeException("Employee name is required");
		}
		Employee employee = new Employee(id.trim(), name.trim());
		if (employees.putIfAbsent(employee.getId(), employee) != null) {
			throw new InvalidEmployeeException("An employee with id " + employee.getId() + " already exists");
		}
		return employee;
	}

	@Override
	public Employee updateEmployee(String id, String name)
			throws EmployeeNotFoundException, InvalidEmployeeException {
		if (id == null || id.isBlank()) {
			throw new EmployeeNotFoundException("Employee id is required");
		}
		if (name == null || name.isBlank()) {
			throw new InvalidEmployeeException("Employee name is required");
		}
		String key = id.trim();
		// Store a new object rather than changing the old one, so a record already
		// handed to a caller never changes underneath it.
		Employee updated = employees.computeIfPresent(key, (k, old) -> new Employee(k, name.trim()));
		if (updated == null) {
			throw new EmployeeNotFoundException("No employee with id " + id);
		}
		return updated;
	}

	@Override
	public Employee deleteEmployee(String id) throws EmployeeNotFoundException {
		if (id == null || id.isBlank()) {
			throw new EmployeeNotFoundException("Employee id is required");
		}
		Employee removed = employees.remove(id.trim());
		if (removed == null) {
			throw new EmployeeNotFoundException("No employee with id " + id);
		}
		return removed;
	}

	@Override
	public List<Employee> listEmployees() {
		List<Employee> result = new ArrayList<>(employees.values());
		result.sort((a, b) -> a.getId().compareTo(b.getId()));
		return result;
	}
}
