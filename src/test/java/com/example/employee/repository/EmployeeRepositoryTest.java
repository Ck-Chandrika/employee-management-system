package com.example.employee.repository;
import com.example.employee.config.TestDatabaseConnection;
import com.example.employee.enums.EmployeeOperationResult;
import com.example.employee.model.Employee;
import com.example.employee.model.EmployeeSearchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeRepositoryTest {
    private EmployeeRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        try(Connection connection = TestDatabaseConnection.getConnection();
            Statement statement = connection.createStatement()){
            statement.executeUpdate("DELETE FROM employees;");
        }
        repository = new EmployeeRepository(TestDatabaseConnection::getConnection);
    }

    private Employee createEmployee(int id, String name, String department, BigDecimal salary) {
        return new Employee(id, name, department, salary);
    }

    @Test
    void shouldAddEmployeeSuccessfully() throws SQLException {
        Employee employee = createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000"));
        EmployeeOperationResult result = repository.addEmployee(employee);
        assertEquals(EmployeeOperationResult.SUCCESS, result);
        assertEquals(1, repository.getEmployees().size());
    }

    @Test
    void shouldReturnAllEmployees() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000")));
        repository.addEmployee(createEmployee(102, "Ravi Teja", "Software", new BigDecimal("26000000")));
        List<Employee> employees = repository.getEmployees();
        assertEquals(2, employees.size());
    }

    @Test
    void shouldReturnEmployeeById() throws SQLException {
        Employee employee = createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000"));
        repository.addEmployee(employee);
        Employee result = repository.getEmployeeById(101);
        assertNotNull(result);
        assertEquals("Chandrika", result.getEmployeeName());
    }

    @Test
    void shouldReturnNullWhenEmployeeIdDoesNotExists() throws SQLException {
        Employee result = repository.getEmployeeById(999);
        assertNull(result);
    }

    @Test
    void shouldUpdateEmployeeSuccessfully() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000")));
        EmployeeOperationResult result = repository.updateEmployee(101, "Chandrika Kammadanam", "Software Engineering", new BigDecimal("26000000"));
        Employee updatedEmployee = repository.getEmployeeById(101);
        assertEquals(EmployeeOperationResult.SUCCESS, result);
        assertEquals("Software Engineering", updatedEmployee.getDepartment());
        assertEquals(0, new BigDecimal("26000000").compareTo(updatedEmployee.getSalary()));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingEmployee() throws SQLException {
        EmployeeOperationResult result = repository.updateEmployee(999, "Chandrika", "Software", new BigDecimal("25000000"));
        assertEquals(EmployeeOperationResult.EMPLOYEE_NOT_FOUND, result);
    }

    @Test
    void shouldDeleteEmployeeSuccessfully() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000")));
        EmployeeOperationResult result = repository.deleteEmployee(101);
        assertEquals(EmployeeOperationResult.SUCCESS, result);
        assertNull(repository.getEmployeeById(101));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingEmployee() throws SQLException {
        EmployeeOperationResult result = repository.deleteEmployee(999);
        assertEquals(EmployeeOperationResult.EMPLOYEE_NOT_FOUND, result);
    }

    @Test
    void shouldFindEmployeesByDepartmentIgnoringCase() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000")));
        repository.addEmployee(createEmployee(102, "Ravi Teja", "IT", new BigDecimal("26000000")));
        List<Employee> employees = repository.getEmployeesByDepartment("software");
        assertEquals(1, employees.size());
        assertEquals(101, employees.get(0).getEmployeeId());
    }

    @Test
    void shouldReturnEmptyListForBlankDepartment() throws SQLException {
        List<Employee> employees = repository.getEmployeesByDepartment(" ");
        assertTrue(employees.isEmpty());
    }

    @Test
    void shouldReturnHighestPaidEmployee() throws SQLException {
        repository.addEmployee(createEmployee(101,  "Chandrika", "Software", new BigDecimal("24000000")));
        repository.addEmployee(createEmployee(102, "Ravi Teja",  "Software", new BigDecimal("26000000")));
        repository.addEmployee(createEmployee(103, "Chandrika", "Software", new BigDecimal("25000000")));
        Employee employee = repository.getHighestSalaryEmployee();
        assertNotNull(employee);
        assertEquals(102, employee.getEmployeeId());
        assertEquals(0, new BigDecimal("26000000").compareTo(employee.getSalary()));
    }

    @Test
    void shouldReturnNullWhenNoEmployeesExistsForHighestSalary() throws SQLException {
        Employee result = repository.getHighestSalaryEmployee();
        assertNull(result);
    }

    @Test
    void shouldReturnTopPaidEmployeesInDescendingOrder() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("24000000")));
        repository.addEmployee(createEmployee(102, "Ravi Teja", "IT", new BigDecimal("26000000")));
        repository.addEmployee(createEmployee(103, "Priya", "HR", new BigDecimal("25000000")));
        List<Employee> topPaidEmployees = repository.getTopPaidEmployees(2);
        assertEquals(2, topPaidEmployees.size());
        assertEquals(102, topPaidEmployees.get(0).getEmployeeId());
        assertEquals(103, topPaidEmployees.get(1).getEmployeeId());
    }

    @Test
    void shouldReturnEmptyListWhenTopPaidCountIsZeroOrNegative() throws SQLException {
        assertTrue(repository.getTopPaidEmployees(0).isEmpty());
        assertTrue(repository.getTopPaidEmployees(-1).isEmpty());
    }

    @Test
    void shouldReturnSuccessWhenSearchingForExistingEmployee() throws SQLException {
        repository.addEmployee(createEmployee(101, "Chandrika", "Software", new BigDecimal("25000000")));
        EmployeeSearchResult result = repository.searchEmployeeById(101);
        assertEquals(EmployeeOperationResult.SUCCESS, result.getResult());
        assertNotNull(result.getEmployee());
    }

    @Test
    void shouldReturnNotFoundWhenSearchingForMissingEmployee() throws SQLException {
        EmployeeSearchResult result = repository.searchEmployeeById(123123);
        assertEquals(EmployeeOperationResult.EMPLOYEE_NOT_FOUND, result.getResult());
        assertNull(result.getEmployee());
    }

    @Test
    void shouldReturnInvalidIdWhenSearchingWithInvalidId() throws SQLException {
        EmployeeSearchResult result = repository.searchEmployeeById(0);
        assertEquals(EmployeeOperationResult.INVALID_ID, result.getResult());
        assertNull(result.getEmployee());
    }
}
