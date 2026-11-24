package com.example.employee;

import com.example.employee.config.DatabaseConnection;
import com.example.employee.model.Employee;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcSelectTest {
    public static void main(String[] args) {
        String sql = """
                SELECT id, employee_name, department, salary FROM employees
                """;
        try(Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()){

            List<Employee> employees = new ArrayList<>();
            while(resultSet.next()){
                int id = resultSet.getInt("id");
                String name = resultSet.getString("employee_name");
                String department = resultSet.getString("department");
                BigDecimal salary = resultSet.getBigDecimal("salary");

                Employee e = new Employee(id, name, department, salary);
                employees.add(e);
            }
            for(Employee employee : employees){
                System.out.println(employee);
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
    }
}
