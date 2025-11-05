package com.weIntern;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.weIntern.entity.Question;
import com.weIntern.entity.Quiz;
import com.weIntern.repository.QuizRepository;

@SpringBootApplication
public class InternshipOnlineQuizSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(InternshipOnlineQuizSystemApplication.class, args);
		System.out.println("🚀 Online Quiz System started at http://localhost:8080/");
	}
	
	@Bean
    public CommandLineRunner loadData(QuizRepository quizRepo) {
        return args -> {
            if (quizRepo.count() == 0) {
                Question q1 = new Question(null, "What is JVM?", "Java Virtual Machine", "Java Very Machine", "Just Virtual Machine", "None", "A", "MCQ");
                Question q2 = new Question(null, "Which keyword is used to inherit a class?", "implement", "extends", "inherits", "None", "B", "MCQ");
                Question q3 = new Question(null, "Is Java platform independent?", "True", "False", "Partially", "None", "A", "TRUE_FALSE");

                Quiz quiz = new Quiz();
                quiz.setTitle("Java Basics Quiz");
                quiz.setQuestions(Arrays.asList(q1, q2, q3));

                quizRepo.save(quiz);
                System.out.println("✅ Sample quiz data inserted.");
            }
        };
    }

}
