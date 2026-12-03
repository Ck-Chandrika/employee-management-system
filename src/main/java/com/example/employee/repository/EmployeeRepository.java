package com.example.employee.repository;

import com.example.employee.config.ConnectionProvider;
import com.example.employee.config.DatabaseConnection;
import com.example.employee.enums.EmployeeOperationResult;
import com.example.employee.model.Employee;
import com.example.employee.model.EmployeeSearchResult;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository {
    private final ConnectionProvider connectionProvider;
    public EmployeeRepository(){
//        this(DatabaseConnection::getConnection);
        ConnectionProvider provider = DatabaseConnection::getConnection;
        this.connectionProvider = provider;
    }
    public EmployeeRepository(ConnectionProvider connectionProvider){
        this.connectionProvider = connectionProvider;
    }
    public EmployeeOperationResult addEmployee(Employee employee) throws SQLException{
        String sql = """
                    INSERT INTO employees
                    (id, employee_name, department, salary)
                    VALUES (?, ?, ?, ?)
                """;
        try(Connection connection  = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, employee.getEmployeeId());
            statement.setString(2, employee.getEmployeeName());
            statement.setString(3, employee.getDepartment());
            statement.setBigDecimal(4, employee.getSalary());
            int rowInsertId = statement.executeUpdate();
            if(rowInsertId == 1){
                return EmployeeOperationResult.SUCCESS;
            }
            return EmployeeOperationResult.INVALID_EMPLOYEE;
        }
    }
    public List<Employee> getEmployees() throws SQLException{
        String sql = """
                    SELECT id, employee_name, department, salary
                    FROM employees
                """;
        List<Employee> employees  = new ArrayList<>();
        try(Connection connection  = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){
            while(resultSet.next()){
                Employee employee = new Employee(
                    resultSet.getInt("id"),
                    resultSet.getString("employee_name"),
                    resultSet.getString("department"),
                    resultSet.getBigDecimal("salary")
                );
                employees.add(employee);
            }
        }
        return employees;
    }
    public Employee getEmployeeById(int id) throws SQLException{
        String sql = """
                SELECT id, employee_name, department, salary
                FROM employees WHERE id = ?
                """;
        try(Connection connection = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1, id);
            try(ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Employee employee = new Employee(
                            resultSet.getInt("id"),
                            resultSet.getString("employee_name"),
                            resultSet.getString("department"),
                            resultSet.getBigDecimal("salary")
                    );
                    return employee;
                }
                return null;
            }
        }
    }
    public EmployeeOperationResult updateEmployee(int id, String name, String department, BigDecimal salary) throws SQLException{
        String sql = """
                    UPDATE employees SET employee_name = ?, department = ?, salary = ? 
                    WHERE id = ?
                """;
        try(Connection connection  = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setString(1, name);
            statement.setString(2, department);
            statement.setBigDecimal(3, salary);
            statement.setInt(4, id);
            int rowsUpdated = statement.executeUpdate();
            if(rowsUpdated == 1){
                return EmployeeOperationResult.SUCCESS;
            }
            return EmployeeOperationResult.EMPLOYEE_NOT_FOUND;
        }
    }
    public EmployeeOperationResult deleteEmployee(int id) throws SQLException{
        String sql = """
                DELETE FROM employees WHERE id = ?
                """;
        try(Connection connection = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ){
            statement.setInt(1, id);
            int rowsDeleted = statement.executeUpdate();
            if(rowsDeleted == 1) {
                return EmployeeOperationResult.SUCCESS;
            }
            return EmployeeOperationResult.EMPLOYEE_NOT_FOUND;
        }
    }
    public List<Employee> getEmployeesByDepartment(String department) throws SQLException{
        List<Employee> employees = new ArrayList<>();
        String sql = """
                SELECT id, employee_name, department, salary
                FROM employees WHERE department = ?
                """;
        try(Connection connection = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setString(1, department);
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    Employee employee = new Employee(
                            resultSet.getInt("id"),
                            resultSet.getString("employee_name"),
                            resultSet.getString("department"),
                            resultSet.getBigDecimal("salary")
                    );
                    employees.add(employee);
                }
            }
        }
        return employees;
    }

    public Employee getHighestSalaryEmployee() throws SQLException{
        String sql = """
                SELECT id, employee_name, department, salary
                FROM employees
                ORDER BY salary DESC LIMIT 1
                """;
        try(Connection connection = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()
        ){
            if(resultSet.next()){
                Employee employee = new Employee(
                        resultSet.getInt("id"),
                        resultSet.getString("employee_name"),
                        resultSet.getString("department"),
                        resultSet.getBigDecimal("salary")
                );
                return employee;
            }
            return null;
        }
    }

    public List<Employee> getTopPaidEmployees(int count) throws SQLException{
        if (count <= 0) {
            return new ArrayList<>();
        }
        List<Employee> employees = new ArrayList<>();
        String sql = """
                SELECT id, employee_name, department, salary
                FROM employees
                ORDER BY salary DESC
                LIMIT ?
                """;
        try(Connection connection = connectionProvider.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setInt(1, count);
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    Employee employee = new Employee(
                        resultSet.getInt("id"),
                        resultSet.getString("employee_name"),
                        resultSet.getString("department"),
                        resultSet.getBigDecimal("salary")
                    );
                    employees.add(employee);
                }
            }
        }
        return employees;
    }
    public EmployeeSearchResult searchEmployeeById(int id) throws SQLException{
        if(id <= 0){
            return new EmployeeSearchResult(EmployeeOperationResult.INVALID_ID, null);
        }
        Employee employee = getEmployeeById(id);
        if(employee == null){
            return new EmployeeSearchResult(EmployeeOperationResult.EMPLOYEE_NOT_FOUND, null);
        }
        return new EmployeeSearchResult(EmployeeOperationResult.SUCCESS, employee);
    }
}
