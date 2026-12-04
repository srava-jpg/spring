
package com.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Candidate uploads a PDF resume.
//Your existing ResumeAnalyzerService.java extracts the resume skills.
//The service identifies the matched skills, such as Java, JDBC, MySQL and React.
//A new Java class generates technical interview questions based on those skills.
//The questions are displayed on your existing score.jsp result page.

public class GenerateInterviewQuestions {

    public List<String> generateQuestions(List<String> skills) {

        List<String> questions = new ArrayList<>();

        Map<String, List<String>> questionBank = new LinkedHashMap<>();

        // Java questions
        questionBank.put("java", Arrays.asList(
            "What are the main principles of Object-Oriented Programming in Java?",
            "What is the difference between an interface and an abstract class?",
            "What is the difference between == and equals() in Java?"
        ));

        // JDBC questions
        questionBank.put("jdbc", Arrays.asList(
            "What is JDBC and why is it used?",
            "What is the difference between Statement and PreparedStatement?",
            "What are the steps to connect a Java application to a database?"
        ));

        // Servlet questions
        questionBank.put("servlets", Arrays.asList(
            "What is a Servlet in Java?",
            "What is the difference between doGet() and doPost()?",
            "What is the Servlet life cycle?"
        ));

        // Spring Boot questions
        questionBank.put("spring boot", Arrays.asList(
            "What is Spring Boot?",
            "What is dependency injection?",
            "What is the purpose of the @RestController annotation?"
        ));

        // MySQL questions
        questionBank.put("mysql", Arrays.asList(
            "What is the difference between a primary key and a foreign key?",
            "What is a JOIN in MySQL?",
            "What is the difference between DELETE, DROP and TRUNCATE?"
        ));

        // React questions
        questionBank.put("react", Arrays.asList(
            "What is React and why is it used?",
            "What is the difference between props and state?",
            "What are React hooks?"
        ));

        // HTML questions
        questionBank.put("html", Arrays.asList(
            "What is the difference between HTML and HTML5?",
            "What are semantic HTML elements?",
            "What is the purpose of forms in HTML?"
        ));

        // CSS questions
        questionBank.put("css", Arrays.asList(
            "What is the CSS box model?",
            "What is the difference between Flexbox and Grid?",
            "What is the difference between class and ID selectors?"
        ));

        // JavaScript questions
        questionBank.put("javascript", Arrays.asList(
            "What is the difference between var, let and const?",
            "What is the difference between == and ===?",
            "What is a JavaScript promise?"
        ));

        // Hibernate questions
        questionBank.put("hibernate", Arrays.asList(
            "What is Hibernate?",
            "What is ORM?",
            "What is the difference between get() and load()?"
        ));

        // Python questions
        questionBank.put("python", Arrays.asList(
            "What are the main features of Python?",
            "What is the difference between a list and a tuple?",
            "What is a dictionary in Python?"
        ));

        // C++ questions
        questionBank.put("c++", Arrays.asList(
            "What is the difference between C and C++?",
            "What is a constructor in C++?",
            "What is function overloading?"
        ));

        // Generate questions for detected skills
        for (String skill : skills) {

            List<String> skillQuestions =
                questionBank.get(skill.toLowerCase().trim());

            if (skillQuestions != null) {

                for (String question : skillQuestions) {

                    questions.add(question);

                    // Limit to 10 questions
                    if (questions.size() >= 10) {
                        return questions;
                    }
                }
            }
        }

        if (questions.isEmpty()) {
            questions.add(
                "Explain your most important technical project."
            );
            questions.add(
                "Which programming language are you most comfortable with?"
            );
        }

        return questions;
    }
}
