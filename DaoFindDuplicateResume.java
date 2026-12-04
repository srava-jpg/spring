package com.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

// This method Receives the SHA-256 hash of the uploaded resume.
//Checks the candidates table for that hash.
//If the count is greater than zero, returns true (duplicate).
//Otherwise, returns false (new resume). 

public class DaoFindDuplicateResume {

	// METHOD 2: Check whether resume already exists
    public boolean isDuplicateResume(String resumeHash1) throws Exception {

        String sql = "SELECT COUNT(*) FROM candidates WHERE resume_hash = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, resumeHash1);

            try(ResultSet rs = ps.executeQuery() ) {

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        }

        return false;
    }
}
