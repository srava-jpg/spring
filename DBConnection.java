
package com.example;

import java.sql.Connection;
import java.sql.DriverManager;


public class DBConnection {

    

    public static Connection getConnection()  throws Exception {
 

        	Class.forName("com.mysql.cj.jdbc.Driver");	// This loads the MySQL JDBC driver class.
            // Establish database connection
             return  DriverManager.getConnection("jdbc:mysql://localhost:3306/ResumeAnalyzerDB1", "root", "root"); //This is where the actual database connection is established

            
    }
}
