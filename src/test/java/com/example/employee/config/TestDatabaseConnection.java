package com.example.employee.config;

import java.io.IOException; //handles errors while reading input file
import java.io.InputStream; //reads data from a resource or a file
import java.sql.Connection;//represents a database connection// Connection is an interface provided by java JDBC
import java.sql.DriverManager;//creates database connection
import java.sql.SQLException;// handles database related errors
import java.util.Properties;//reads key value configuration data

public class TestDatabaseConnection {
    public static Connection getConnection() throws SQLException{
        Properties properties = new Properties();
        try(InputStream inputStream = TestDatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("db-test.properties")){
            if(inputStream == null){
                throw new IllegalStateException("db-test.properties file not found");
            }
            properties.load(inputStream);
        } catch(IOException e){
            throw new RuntimeException("Unable to load database configuration, ", e);
        }
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }
    public static void main(String[] args){
        try(Connection connection = TestDatabaseConnection.getConnection()){
            System.out.println("Database connection established");
            System.out.println("Database : " + connection.getCatalog());
        } catch(SQLException e){
            e.printStackTrace();
        }
    }
}
