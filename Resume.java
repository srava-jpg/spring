
package com.example;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.io.ByteArrayInputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

// The recruiter enter the job description and required skills, upload a candidate's resume, and click Analyse Resume. The backend compares the resume against the recruiter's actual requirements and sends interview call like selected or not as the result back to the same React webpage.
// ******Main moto: 
// Job Description entered by the recruiter
// Job Role: Java Developer
// Required Skills: Java, JDBC, Servlets, Spring Boot, MySQL, React
// Experience: 0-2 years
// Then candidate upload the resume. Then recruiter compares required skills with CAndidate skills. And based on that he can select the candidate

// React – Accepts the resume and job description.
// Resume Servlet – Receives the uploaded resume.
// DAO (Data Access Object) – Executes SQL queries to store information.
// DBConnection – Establishes a connection between Java and MySQL.

//"formData.append("resume", resume);" - It sends the selected file from react with the field name "resume". In Java Servlet, you receive that file using: "Part filePart = request.getPart("resume");"
//Normally, a Servlet receives ordinary form parameters using request.getParameter(). But we use React frontend sends a file using multipart/form-data.  So we use @MultipartConfig to enable multipart file processing.
// "Part filePart = request.getPart("resume");" - This receives the uploaded file. WHere "Part is an interface provided by Jakarta Servlet API."
// "String fileName = filePart.getSubmittedFileName();"  - Returns the original filename. like Sravan_Resume.pdf
// "long fileSize = filePart.getSize();"  - Returns the file size in bytes.  "getInputStream()" - This gives you access to the actual contents of the uploaded file.
// "readAllBytes()" -  Reads the file contents into a byte array.  You can later pass these bytes to PDFBox or Apache POI to extract text from PDF, DOC and DOCX files.

//React Frontend  - Resume PDF/DOCX + Job Description.  HTTP POST : It sends multipart/form-data because resume is a file
//Imagine a user uploads:
//- File name: Sravan_Resume.pdf
//- File size: 2 MB
//- Job description: Java Developer
//- Required skills: Java, JDBC, Servlets, MySQL, React.
// Apache PDFBox -	Extract text from PDF
// Apache POI -	Extract text from DOC/DOCX

//Resume Servlet  - Receives file using request.getPart(). Extract resume text and identify skills
// Your current Servlet does not call DAO yet. You need to add this after extracting the resume text and identifying skills:

//DAOResumeAnalyzer  - Prepares and executes INSERT query. Calls DBConnection.getConnection().

//DBConnection  - DriverManager establishes JDBC connection
// "Connection con = DBConnection.getConnection();". This is the connection between DAO and DBConnection. 

//MySQL Database  - Resume information is stored in candidates table

@WebServlet("/upload")

@MultipartConfig(
    maxFileSize = 6 * 1024 * 1024,
    maxRequestSize = 7 * 1024 * 1024
)

public class Resume extends HttpServlet {

    private ResumeAnalyzerService analyzer =
            new ResumeAnalyzerService();

    private void setCorsHeaders(HttpServletResponse response) {

        response.setHeader(
            "Access-Control-Allow-Origin",
            "http://localhost:3000"
        );

        response.setHeader(
            "Access-Control-Allow-Methods",
            "POST, OPTIONS"
        );

        response.setHeader(
            "Access-Control-Allow-Headers",
            "Content-Type"
        );
    }

    @Override
    protected void doOptions(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setCorsHeaders(response);

        ObjectMapper mapper = new ObjectMapper();

        try {
            // 1. Receive uploaded resume
            Part filePart = request.getPart("resume");

            if (filePart == null || filePart.getSize() == 0) {
                response.sendError(400, "Please upload a resume.");
                return;
            }

            // 2. Get filename
            String fileName = filePart.getSubmittedFileName();

            // 3. Get job description
            String jobDescription =
                    request.getParameter("jobDescription");

            if (jobDescription == null ||
                    jobDescription.trim().isEmpty()) {

                response.sendError(400, "Please enter a job description.");
                return;
            }

            // 4. Read uploaded file
            byte[] fileData;

            try (InputStream input = filePart.getInputStream()) {
                fileData = input.readAllBytes();
            }

            // 5. Call service to analyse resume
            ResumeAnalyzerService.AnalysisResult result =
                    analyzer.analyzeResume(
                        fileData,
                        fileName,
                        jobDescription
                    );

            // 6. Send results to JSP
            request.setAttribute("fileName", fileName);
            request.setAttribute("resumeScore", result.resumeScore);
            request.setAttribute(
                "matchingPercentage",
                result.matchingPercentage
            );
            request.setAttribute(
                "interviewStatus",
                result.interviewStatus
            );
            request.setAttribute("matchedSkills", result.matchedSkills);
            request.setAttribute("requiredSkills", result.requiredSkills);
            request.setAttribute("interviewQuestions", result.interview);

            response.setContentType("text/html");
            response.setCharacterEncoding("UTF-8");

            request.getRequestDispatcher("/WEB-INF/score.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            mapper.writeValue(
                response.getWriter(),
                java.util.Map.of("error", e.getMessage())
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            mapper.writeValue(
                response.getWriter(),
                java.util.Map.of("error", "Resume analysis failed.")
            );
        }
    }
}