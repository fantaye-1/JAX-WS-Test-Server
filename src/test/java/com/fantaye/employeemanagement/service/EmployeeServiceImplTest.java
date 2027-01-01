package com.fantaye.employeemanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.fantaye.employeemanagement.domain.Employee;

class EmployeeServiceImplTest {

	private final EmployeeServiceImpl service = new EmployeeServiceImpl(List.of(
			new Employee("2", "Sara"),
			new Employee("1", "Abrham")));

	@Test
	void findsEmployeeByRequestedId() throws EmployeeNotFoundException {
		assertEquals(new Employee("2", "Sara"), service.getEmployeeById("2"));
		assertEquals(new Employee("1", "Abrham"), service.getEmployeeById(" 1 "));
	}

	@Test
	void unknownIdThrows() {
		EmployeeNotFoundException e = assertThrows(EmployeeNotFoundException.class,
				() -> service.getEmployeeById("99"));
		assertEquals("No employee with id 99", e.getMessage());
	}

	@Test
	void blankOrNullIdThrows() {
		assertThrows(EmployeeNotFoundException.class, () -> service.getEmployeeById(" "));
		assertThrows(EmployeeNotFoundException.class, () -> service.getEmployeeById(null));
	}

	@Test
	void listsEmployeesSortedById() {
		assertEquals(List.of(new Employee("1", "Abrham"), new Employee("2", "Sara")),
				service.listEmployees());
	}

	@Test
	void defaultConstructorHasSampleData() throws EmployeeNotFoundException {
		EmployeeServiceImpl defaults = new EmployeeServiceImpl();
		assertEquals(3, defaults.listEmployees().size());
		assertEquals("Abrham Fantaye", defaults.getEmployeeById("1").getName());
	}

	@Test
	void addsNewEmployeeWithTrimmedFields() throws Exception {
		Employee added = service.addEmployee(" 3 ", "  Daniel ");

		assertEquals(new Employee("3", "Daniel"), added);
		assertEquals(added, service.getEmployeeById("3"));
		assertEquals(3, service.listEmployees().size());
	}

	@Test
	void rejectsDuplicateIdAndKeepsOriginal() throws Exception {
		InvalidEmployeeException e = assertThrows(InvalidEmployeeException.class,
				() -> service.addEmployee("1", "Someone Else"));
		assertEquals("An employee with id 1 already exists", e.getMessage());
		assertEquals("Abrham", service.getEmployeeById("1").getName());
	}

	@Test
	void rejectsMissingIdOrName() {
		assertEquals("Employee id is required", assertThrows(InvalidEmployeeException.class,
				() -> service.addEmployee(" ", "Name")).getMessage());
		assertEquals("Employee id is required", assertThrows(InvalidEmployeeException.class,
				() -> service.addEmployee(null, "Name")).getMessage());
		assertEquals("Employee name is required", assertThrows(InvalidEmployeeException.class,
				() -> service.addEmployee("5", "")).getMessage());
		assertEquals("Employee name is required", assertThrows(InvalidEmployeeException.class,
				() -> service.addEmployee("5", null)).getMessage());
		assertEquals(2, service.listEmployees().size());
	}

	@Test
	void deletesEmployeeAndReturnsIt() throws Exception {
		assertEquals(new Employee("2", "Sara"), service.deleteEmployee(" 2 "));

		assertEquals(List.of(new Employee("1", "Abrham")), service.listEmployees());
		assertThrows(EmployeeNotFoundException.class, () -> service.getEmployeeById("2"));
	}

	@Test
	void deletingUnknownOrBlankIdThrowsAndChangesNothing() {
		assertEquals("No employee with id 99", assertThrows(EmployeeNotFoundException.class,
				() -> service.deleteEmployee("99")).getMessage());
		assertEquals("Employee id is required", assertThrows(EmployeeNotFoundException.class,
				() -> service.deleteEmployee(" ")).getMessage());
		assertEquals("Employee id is required", assertThrows(EmployeeNotFoundException.class,
				() -> service.deleteEmployee(null)).getMessage());
		assertEquals(2, service.listEmployees().size());
	}

	@Test
	void deletedIdCanBeAddedAgain() throws Exception {
		service.deleteEmployee("1");

		assertEquals(new Employee("1", "New Hire"), service.addEmployee("1", "New Hire"));
	}

	@Test
	void updatesNameWithTrimmedFields() throws Exception {
		Employee updated = service.updateEmployee(" 2 ", "  Sara Kebede ");

		assertEquals(new Employee("2", "Sara Kebede"), updated);
		assertEquals(updated, service.getEmployeeById("2"));
		assertEquals(2, service.listEmployees().size());
	}

	@Test
	void updateDoesNotChangeRecordAlreadyReturned() throws Exception {
		Employee before = service.getEmployeeById("1");

		service.updateEmployee("1", "Abrham F.");

		assertEquals("Abrham", before.getName());
		assertEquals("Abrham F.", service.getEmployeeById("1").getName());
	}

	@Test
	void updatingUnknownOrBlankIdThrowsAndAddsNothing() {
		assertEquals("No employee with id 99", assertThrows(EmployeeNotFoundException.class,
				() -> service.updateEmployee("99", "Nobody")).getMessage());
		assertEquals("Employee id is required", assertThrows(EmployeeNotFoundException.class,
				() -> service.updateEmployee(" ", "Nobody")).getMessage());
		assertEquals("Employee id is required", assertThrows(EmployeeNotFoundException.class,
				() -> service.updateEmployee(null, "Nobody")).getMessage());
		assertEquals(2, service.listEmployees().size());
	}

	@Test
	void updatingWithBlankNameThrowsAndKeepsOriginal() throws Exception {
		assertEquals("Employee name is required", assertThrows(InvalidEmployeeException.class,
				() -> service.updateEmployee("1", " ")).getMessage());
		assertEquals("Employee name is required", assertThrows(InvalidEmployeeException.class,
				() -> service.updateEmployee("1", null)).getMessage());
		assertEquals("Abrham", service.getEmployeeById("1").getName());
	}
}
