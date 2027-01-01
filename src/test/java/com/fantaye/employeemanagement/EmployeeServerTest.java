package com.fantaye.employeemanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javax.xml.namespace.QName;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.fantaye.employeemanagement.service.EmployeeNotFoundException;
import com.fantaye.employeemanagement.service.EmployeeService;
import com.fantaye.employeemanagement.service.InvalidEmployeeException;

import jakarta.xml.ws.Endpoint;
import jakarta.xml.ws.Service;

/** Publishes the real endpoint on a free local port and calls it over SOAP. */
class EmployeeServerTest {

	private static Endpoint endpoint;
	private static String address;

	@BeforeAll
	static void start() throws IOException {
		int port;
		try (ServerSocket socket = new ServerSocket(0)) {
			port = socket.getLocalPort();
		}
		address = "http://localhost:" + port + "/EmployeeService";
		endpoint = EmployeeServer.publish(address);
	}

	@AfterAll
	static void stop() {
		if (endpoint != null) {
			endpoint.stop();
		}
	}

	@Test
	void servesWsdl() throws Exception {
		HttpResponse<String> response = HttpClient.newHttpClient().send(
				HttpRequest.newBuilder(URI.create(address + "?wsdl")).build(),
				HttpResponse.BodyHandlers.ofString());
		assertEquals(200, response.statusCode());
		assertTrue(response.body().contains("getEmployeeById"));
		assertTrue(response.body().contains("listEmployees"));
		assertTrue(response.body().contains("addEmployee"));
		assertTrue(response.body().contains("deleteEmployee"));
		assertTrue(response.body().contains("updateEmployee"));
	}

	@Test
	void soapClientCanCallService() throws Exception {
		EmployeeService client = client();
		assertEquals("Abrham Fantaye", client.getEmployeeById("1").getName());
		// another test may add an employee first, so only check the sample data is there
		assertTrue(client.listEmployees().size() >= 3);
	}

	@Test
	void unknownIdComesBackAsFault() throws Exception {
		EmployeeService client = client();
		EmployeeNotFoundException e = assertThrows(EmployeeNotFoundException.class,
				() -> client.getEmployeeById("99"));
		assertTrue(e.getMessage().contains("99"));
	}

	@Test
	void soapClientCanAddEmployee() throws Exception {
		EmployeeService client = client();
		assertEquals("Hana Girma", client.addEmployee("100", "Hana Girma").getName());
		assertEquals("Hana Girma", client.getEmployeeById("100").getName());

		InvalidEmployeeException e = assertThrows(InvalidEmployeeException.class,
				() -> client.addEmployee("100", "Duplicate"));
		assertTrue(e.getMessage().contains("already exists"));
	}

	@Test
	void soapClientCanDeleteEmployee() throws Exception {
		EmployeeService client = client();
		client.addEmployee("200", "Temp Worker");

		assertEquals("Temp Worker", client.deleteEmployee("200").getName());
		assertThrows(EmployeeNotFoundException.class, () -> client.getEmployeeById("200"));
		assertThrows(EmployeeNotFoundException.class, () -> client.deleteEmployee("200"));
	}

	@Test
	void soapClientCanUpdateEmployee() throws Exception {
		EmployeeService client = client();
		client.addEmployee("300", "Old Name");

		assertEquals("New Name", client.updateEmployee("300", "New Name").getName());
		assertEquals("New Name", client.getEmployeeById("300").getName());
		assertThrows(EmployeeNotFoundException.class, () -> client.updateEmployee("301", "Nobody"));
		InvalidEmployeeException e = assertThrows(InvalidEmployeeException.class,
				() -> client.updateEmployee("300", " "));
		assertTrue(e.getMessage().contains("name is required"));
	}

	@Test
	void addressResolution() {
		assertEquals("http://a/x", EmployeeServer.resolveAddress(new String[] {"http://a/x"}, "http://b/y"));
		assertEquals("http://b/y", EmployeeServer.resolveAddress(new String[0], "http://b/y"));
		assertEquals(EmployeeServer.DEFAULT_ADDRESS, EmployeeServer.resolveAddress(new String[0], null));
	}

	private static EmployeeService client() throws Exception {
		Service service = Service.create(new URL(address + "?wsdl"),
				new QName(EmployeeService.NAMESPACE, "EmployeeService"));
		return service.getPort(EmployeeService.class);
	}
}
