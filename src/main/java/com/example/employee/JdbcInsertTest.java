package com.example.employee;

import com.example.employee.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcInsertTest {
    public static void main(String[] args) {
        String sql = """
                INSERT INTO employees (id, employee_name, department, salary)
                VALUES (?, ?, ?, ?)
                """;
        try(Connection connection = DatabaseConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)){
                preparedStatement.setInt(1, 103);
                preparedStatement.setString(2, "Chandrika 2");
                preparedStatement.setString(3, "Software 3");
                preparedStatement.setBigDecimal(4, new BigDecimal("27000000"));
                int rowInsertId = preparedStatement.executeUpdate();
                System.out.println("Rows Inserted : " + rowInsertId);
        } catch(SQLException e){
            e.printStackTrace();
        }
    }
}
