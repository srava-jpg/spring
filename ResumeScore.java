package com.example;

import java.util.List;

//1. React frontend  - Select resume (PDF/DOC/DOCX) and enter job description.
//
//2. Java Servlet (Resume.java)
//
//Upload resume, process data, calculate results and save to MySQL.
//
//3. JSP (result.jsp)
//
//Display analysis results and Resume Score button.
//
//4. Resume Score
//
//Click the button to display the score out of 100.

//Select a resume file.
//Enter the job description.
//Click Continue to Analysis.
//Your Servlet should receive the resume.
//It should process the resume and save the details to MySQL.
//It should forward the request to result.jsp.
//Click Resume Score to display the score.


//Receive resume
//Get uploaded PDF using request.getPart("resume").
//
//Check duplicate
//Generate SHA-256 hash and check MySQL.
//
//Extract resume text
//Use PDFBox.
//
//Read Job Description
//Get recruiter input using request.getParameter("jobDescription").
//
//Identify required skills
//Compare job description with your allSkills list.
//
//Compare candidate skills
//Calculate matched skills and matching percentage.
//
//Save to MySQL
//Call your DAO.
//
//Display score.jsp
//Show matching percentage, interview status and Resume Score.

public class ResumeScore {

	 public static int calculateResumeScore(String extractedText,
             List<String> skills) {

		 int score = 0;

		 String text = extractedText.toLowerCase();

// Skills score (maximum 40)
		 score += Math.min(skills.size(), 8) * 5;

// Education score (20)
		 if (text.contains("education") || text.contains("b.tech") || text.contains("bachelor") || text.contains("degree")) {
			 score += 20;
		 }

// Experience score (20)
		 if (text.contains("experience") || text.contains("internship") || text.contains("years")) {
			 score += 20;
		 }

// Resume completeness (20)
		 if (text.contains("name:")) {
			 score += 5;
		 }

		 if (text.contains("@")) {
			 score += 5;
		 }

		 if (text.contains("phone") || text.contains("mobile")) {
			 score += 5;
		 }

		 if (text.contains("project")) {
			 score += 5;
		 }

		 return score;
	 }

}
