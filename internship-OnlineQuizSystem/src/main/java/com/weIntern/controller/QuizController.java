package com.weIntern.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.weIntern.entity.Quiz;
import com.weIntern.entity.Result;
import com.weIntern.service.QuizService;
import com.weIntern.service.ResultService;

@Controller
@RequestMapping("/quiz")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @Autowired
    private ResultService resultService;

    // ✅ Show the quiz page
    @GetMapping("/start/{id}")
    public String startQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuizById(id);

        if (quiz == null) {
            model.addAttribute("error", "Quiz not found!");
            return "home";
        }

        model.addAttribute("quiz", quiz);
        model.addAttribute("userAnswers", new ArrayList<>(Collections.nCopies(quiz.getQuestions().size(), "")));
        return "quiz";
    }

    // ✅ Handle quiz submission
    @PostMapping("/submit/{id}")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam(value = "answers", required = false) List<String> answers,
                             @RequestParam("username") String username,
                             Model model) {

        Quiz quiz = quizService.getQuizById(id);

        if (quiz == null) {
            model.addAttribute("error", "Quiz not found!");
            return "home";
        }

        if (answers == null) answers = new ArrayList<>();

        // Ensure the list has an entry for every question
        while (answers.size() < quiz.getQuestions().size()) answers.add("");

        // --- DEBUG OUTPUT ---
        System.out.println("---- DEBUG: User '" + username + "' submitted answers: " + answers);
        List<String> correctLetters = new ArrayList<>();
        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            String raw = quiz.getQuestions().get(i).getCorrectAnswer();
            String derived = null;
            String trimmed = raw == null ? null : raw.trim();
            if (trimmed != null && trimmed.length() == 1) {
                derived = trimmed.toUpperCase();
            } else {
                // try mapping to option text
                String qOptionA = normalize(quiz.getQuestions().get(i).getOptionA());
                String qOptionB = normalize(quiz.getQuestions().get(i).getOptionB());
                String qOptionC = normalize(quiz.getQuestions().get(i).getOptionC());
                String qOptionD = normalize(quiz.getQuestions().get(i).getOptionD());
                if (trimmed != null && normalize(trimmed).equalsIgnoreCase(qOptionA)) derived = "A";
                else if (trimmed != null && normalize(trimmed).equalsIgnoreCase(qOptionB)) derived = "B";
                else if (trimmed != null && normalize(trimmed).equalsIgnoreCase(qOptionC)) derived = "C";
                else if (trimmed != null && normalize(trimmed).equalsIgnoreCase(qOptionD)) derived = "D";
            }
            correctLetters.add(derived == null ? "?" : derived);
        }
        System.out.println("---- DEBUG: Derived correct letters: " + correctLetters);
        // --- END DEBUG OUTPUT ---

        // Calculate score
        int score = quizService.calculateScore(quiz.getQuestions(), answers);

        // Save result
        Result result = new Result(null, username, quiz.getQuestions().size(), score, score * 10);
        resultService.saveResult(result);

        // Add data to model for result page
        model.addAttribute("score", score);
        model.addAttribute("total", quiz.getQuestions().size());
        model.addAttribute("username", username);
        return "result";
    }

    // ✅ small helper for controller debug
    private String normalize(String s) {
        if (s == null) return "";
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
