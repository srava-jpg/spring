
package com.example;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class ResumeAnalyzerService {

    private DaoResumeAnalyzer saveDao = new DaoResumeAnalyzer();
    private DaoFindDuplicateResume duplicateDAO =
            new DaoFindDuplicateResume();
    
    GenerateInterviewQuestions question = new GenerateInterviewQuestions();

    public AnalysisResult analyzeResume(
            byte[] fileData,
            String fileName,
            String jobDescription) throws Exception {

        // 1. Generate resume hash
        String resumeHash1 = generateSHA256(fileData);

        // 2. Check duplicate resume
        if (duplicateDAO.isDuplicateResume(resumeHash1)) {
            throw new IllegalArgumentException(
                "This resume has already been uploaded."
            );
        }

        if (jobDescription == null || jobDescription.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Please enter a job description."
            );
        }
        
        // 3. Extract PDF text
        String extractedText;

        try (PDDocument document = Loader.loadPDF(fileData)) {
            PDFTextStripper stripper = new PDFTextStripper();
            extractedText = stripper.getText(document);
        }

        // 4. Identify required skills from job description
        List<String> allSkills = Arrays.asList(
            "Java", "JDBC", "Servlets",
            "Spring Boot", "MySQL", "React",
            "HTML", "CSS", "JavaScript",
            "Hibernate", "Python", "C++"
        );

        List<String> requiredSkills = new ArrayList<>();

        for (String skill : allSkills) {
            if (jobDescription.toLowerCase()
                    .contains(skill.toLowerCase())) {
                requiredSkills.add(skill);
            }
        }

        if (requiredSkills.isEmpty()) {
            throw new IllegalArgumentException(
                "No recognized technical skills found in job description."
            );
        }

        // 5. Identify matched skills
        List<String> matchedSkills = new ArrayList<>();
        String resumeText = extractedText.toLowerCase();

        for (String skill : requiredSkills) {
            if (resumeText.contains(skill.toLowerCase())) {
                matchedSkills.add(skill);
            }
        }

        // 6. Calculate matching percentage
        double percentage =
            matchedSkills.size() * 100.0 / requiredSkills.size();

        // 7. Calculate resume score
        int resumeScore = ResumeScore.calculateResumeScore(
            extractedText, matchedSkills
        );
      
        
        List<String> interview = question.generateQuestions(matchedSkills);
        // 8. Determine interview status
        String interviewMessage;

        if (percentage >= 70) {
            interviewMessage =
                "Congratulations! You are shortlisted for an interview.";
        } else {
            interviewMessage =
                "Sorry! Your profile does not meet the required skills.";
        }

        // 9. Save resume details
        boolean saved = saveDao.saveResume(
            fileName,
            extractedText,
            matchedSkills,
            resumeHash1
        );

        if (!saved) {
            throw new Exception("Unable to save resume.");
        }

        return new AnalysisResult(
            resumeScore,
            percentage,
            interviewMessage,
            matchedSkills,
            requiredSkills, 
            interview
        );
    }

    // Generate SHA-256 hash
    private String generateSHA256(byte[] fileData) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(fileData);

        StringBuilder hexString = new StringBuilder();

        for (byte b : hashBytes) {
            hexString.append(String.format("%02x", b));
        }

        return hexString.toString();
    }

    // Holds the analysis results
    public static class AnalysisResult {

        public int resumeScore;
        public double matchingPercentage;
        public String interviewStatus;
        public List<String> matchedSkills;
        public List<String> requiredSkills;
        public List<String> interview;

        public AnalysisResult(
                int resumeScore,
                double matchingPercentage,
                String interviewStatus,
                List<String> matchedSkills,
                List<String> requiredSkills, List<String> interview) {

            this.resumeScore = resumeScore;
            this.matchingPercentage = matchingPercentage;
            this.interviewStatus = interviewStatus;
            this.matchedSkills = matchedSkills;
            this.requiredSkills = requiredSkills;
            this.interview = interview;
        }
    }
}
