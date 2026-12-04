
package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
	
//Its responsibility is to communicate with the database and perform SQL operation

public class DaoResumeAnalyzer {

    public boolean saveResume(
            String fileName,
            String extractedText,
            List<String> skills, String resumeHash1) throws Exception {		// We pass the skills from resume in the form of list. Later it is converted into string by using "String.join()"

        String sql = "INSERT INTO candidates "
                   + "(file_name, extracted_text, skills, resume_hash) "
                   + "VALUES (?, ?, ?, ?)";	// This SQL query tells MySQL to insert three values into the candidates table.

        try (
            Connection con = DBConnection.getConnection();	// DAO receives the connection

            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            // Set filename
            ps.setString(1, fileName);

            // Set extracted resume text
            ps.setString(2, extractedText);

            // Convert skills list into String like Java, JDBC, Servlets, MySQL
            String skillData = String.join(", ", skills);

            ps.setString(3, skillData);
            ps.setString(4, resumeHash1);

            // Execute INSERT query
            int rows = ps.executeUpdate();

            if (rows > 0) {		// The DAO returns true to the Servlet.  The Servlet can then send a success response to React.

                System.out.println("Resume saved successfully!");

                return true;
            }

        } 
        return false;
    }
    
    


}

// After the DAO executes the INSERT query, the candidates table will look like this:
// id	file_name			skills
//  1	Sravan_Resume.pdf	Java, JDBC, Servlets, MySQL, React