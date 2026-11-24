package com.example.employee.config;

import java.io.IOException; // handles errors while reading a file
import java.io.InputStream; // reads data from resource or file
import java.sql.DriverManager; // creates database connections
import java.sql.SQLException; // handles database related errors
import java.sql.Connection; // represents a database connection
// Connection it is an interface provided by Java JDBC
import java.util.Properties; // reads key value configurations data

// These are classes provided by java's standard libraries or the JDBC API.

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        // as this methos is static we can call this method using the class name without creating an object.
        Properties properties = new Properties();
        try(InputStream input = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")){
            if(input == null){
                throw new IllegalStateException("db.properties file not found");
            }
            properties.load(input);
        } catch(IOException e) {
            throw new RuntimeException("Unable to load database configuration,", e);
        }
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }
}
