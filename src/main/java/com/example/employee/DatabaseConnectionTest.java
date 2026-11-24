package com.example.employee;

import com.example.employee.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionTest {
    public static void main(String[] args) {
        try(Connection connection = DatabaseConnection.getConnection()){
            System.out.println("Database connection established");
            System.out.println("Database : " + connection.getCatalog());
        } catch(SQLException e){
            e.printStackTrace();
        }
    }
}
